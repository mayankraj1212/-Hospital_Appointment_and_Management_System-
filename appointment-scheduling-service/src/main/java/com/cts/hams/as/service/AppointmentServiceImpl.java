package com.cts.hams.as.service;

import com.cts.hams.as.client.NotificationClient;
import com.cts.hams.as.client.SlotClient;
import com.cts.hams.as.dto.AppointmentRequestDTO;
import com.cts.hams.as.dto.AppointmentResponseDTO;
import com.cts.hams.as.dto.NotificationRequestDTO;
import com.cts.hams.as.dto.RescheduleRequestDTO;
import com.cts.hams.as.entity.Appointment;
import com.cts.hams.as.enums.AppointmentStatus;
import com.cts.hams.as.exception.AppointmentNotFoundException;
import com.cts.hams.as.exception.SlotUnavailableException;
import com.cts.hams.as.repository.AppointmentRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final SlotClient slotClient;
    private final NotificationClient notificationClient;

    // ─────────────────────────────────────────────────────────────────────────
    // BOOK APPOINTMENT
    //
    // Rule 1 — One per day: a patient cannot have two appointments on the same date.
    // Rule 2 — No dual booking: slot is locked atomically via bookSlot().
    //           SlotServiceImpl.markSlotAsBooked() is @Transactional and transitions
    //           AVAILABLE → BOOKED. If two patients try at the same time, the second
    //           call throws — so only one appointment is ever saved for a slot.
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public AppointmentResponseDTO bookAppointment(AppointmentRequestDTO req) {

        // Rule 1: one appointment per patient per day
        if (appointmentRepository.existsByPatientIdAndAppointmentDateAndStatus(
                req.getPatientId(), req.getAppointmentDate(), AppointmentStatus.SCHEDULED)) {
            throw new SlotUnavailableException(
                    "You already have an appointment on " + req.getAppointmentDate()
                    + ". Only one appointment per day is allowed.");
        }

        // Rule 2: lock the slot first — this is the atomic gate against dual booking.
        // If this throws, no appointment row is written.
        try {
            slotClient.bookSlot(req.getSlotId(), req.getPatientId());
        } catch (FeignException e) {
            log.warn("Slot lock failed | slotId={} | {}", req.getSlotId(), e.getMessage());
            throw new SlotUnavailableException(
                    "This slot is not available. Please choose another slot.");
        }

        // Slot is now locked — save the appointment
        Appointment saved = appointmentRepository.save(
                Appointment.builder()
                        .patientId(req.getPatientId())
                        .patientName(req.getPatientName())
                        .doctorId(req.getDoctorId())
                        .doctorName(req.getDoctorName())
                        .department(req.getDepartment())
                        .slotId(req.getSlotId())
                        .slotTime(req.getSlotTime())
                        .appointmentDate(req.getAppointmentDate())
                        .status(AppointmentStatus.SCHEDULED)
                        .build()
        );

        log.info("Appointment booked | id={} patientId={} doctorId={} date={}",
                saved.getAppointmentId(), saved.getPatientId(),
                saved.getDoctorId(), saved.getAppointmentDate());

        sendNotification(saved, "BOOKED");

        return mapToDTO(saved, "Appointment booked successfully with Dr. "
                + saved.getDoctorName() + " on " + saved.getAppointmentDate()
                + " at " + saved.getSlotTime());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // COMPLETE APPOINTMENT
    // Called by hams-medical via Feign after doctor saves medical history.
    // Idempotent — if already COMPLETED, returns quietly.
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public AppointmentResponseDTO completeAppointment(Integer appointmentId) {
        Appointment a = findOrThrow(appointmentId);

        if (a.getStatus() == AppointmentStatus.COMPLETED) {
            return mapToDTO(a, "Appointment already completed.");
        }
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot complete a cancelled appointment.");
        }

        a.setStatus(AppointmentStatus.COMPLETED);
        Appointment updated = appointmentRepository.save(a);
        log.info("Appointment {} marked COMPLETED", appointmentId);

        return mapToDTO(updated, "Appointment marked as completed.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CANCEL APPOINTMENT
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public AppointmentResponseDTO cancelAppointment(Integer appointmentId) {
        Appointment a = findOrThrow(appointmentId);

        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Appointment is already cancelled.");
        }

        a.setStatus(AppointmentStatus.CANCELLED);
        Appointment updated = appointmentRepository.save(a);

        // Release slot so another patient can book it
        try {
            slotClient.cancelSlot(a.getSlotId(), a.getPatientId());
        } catch (FeignException e) {
            log.warn("Could not release slot {} after cancellation: {}",
                    a.getSlotId(), e.getMessage());
        }

        sendNotification(updated, "CANCELLED");
        return mapToDTO(updated, "Appointment cancelled successfully.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // RESCHEDULE APPOINTMENT
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public AppointmentResponseDTO rescheduleAppointment(Integer appointmentId,
                                                        RescheduleRequestDTO req) {
        Appointment a = findOrThrow(appointmentId);

        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot reschedule a cancelled appointment.");
        }
        if (a.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot reschedule a completed appointment.");
        }

        LocalDate targetDate = req.getNewDate() != null ? req.getNewDate() : a.getAppointmentDate();

        // One-per-day check (exclude this appointment's own slot)
        if (appointmentRepository.existsByPatientIdAndAppointmentDateAndStatusAndAppointmentIdNot(
                a.getPatientId(), targetDate, AppointmentStatus.SCHEDULED, appointmentId)) {
            throw new SlotUnavailableException(
                    "You already have an appointment on " + targetDate
                    + ". Only one appointment per day is allowed.");
        }

        Integer oldSlotId = a.getSlotId();

        // Lock new slot first
        try {
            slotClient.bookSlot(req.getNewSlotId(), a.getPatientId());
        } catch (FeignException e) {
            throw new SlotUnavailableException(
                    "The selected slot is not available. Please choose a different slot.");
        }

        // Release old slot
        try {
            slotClient.cancelSlot(oldSlotId, a.getPatientId());
        } catch (FeignException e) {
            log.warn("Could not release old slot {}: {}", oldSlotId, e.getMessage());
        }

        a.setSlotId(req.getNewSlotId());
        if (req.getNewDate() != null) a.setAppointmentDate(req.getNewDate());
        a.setStatus(AppointmentStatus.SCHEDULED);

        Appointment updated = appointmentRepository.save(a);
        sendNotification(updated, "RESCHEDULED");

        return mapToDTO(updated, "Appointment rescheduled successfully.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public AppointmentResponseDTO getAppointmentById(Integer appointmentId) {
        return mapToDTO(findOrThrow(appointmentId), null);
    }

    @Override
    public List<AppointmentResponseDTO> getAppointmentsByPatient(Integer patientId) {
        return appointmentRepository.findByPatientId(patientId)
                .stream().map(a -> mapToDTO(a, null)).collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponseDTO> getAppointmentsByDoctor(Integer doctorId) {
        return appointmentRepository.findByDoctorId(doctorId)
                .stream().map(a -> mapToDTO(a, null)).collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponseDTO> getAllAppointments() {
        return appointmentRepository.findAll()
                .stream().map(a -> mapToDTO(a, null)).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────────
    private Appointment findOrThrow(Integer id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found with ID: " + id));
    }

    private AppointmentResponseDTO mapToDTO(Appointment a, String message) {
        return AppointmentResponseDTO.builder()
                .appointmentId(a.getAppointmentId())
                .appointmentDate(a.getAppointmentDate())
                .patientId(a.getPatientId())
                .patientName(a.getPatientName())
                .doctorId(a.getDoctorId())
                .doctorName(a.getDoctorName())
                .department(a.getDepartment())
                .slotId(a.getSlotId())
                .slotTime(a.getSlotTime())
                .status(a.getStatus())
                .roomNumber(a.getDoctorId() != null
                        ? String.format("OPD-%03d", a.getDoctorId()) : null)
                .message(message)
                .build();
    }

    private void sendNotification(Appointment a, String eventType) {
        try {
            String type = switch (eventType) {
                case "BOOKED"      -> "APPOINTMENT_BOOKED";
                case "CANCELLED"   -> "APPOINTMENT_CANCELLED";
                case "RESCHEDULED" -> "RESCHEDULE_ALERT";
                default            -> "APPOINTMENT_BOOKED";
            };
            notificationClient.sendNotification(
                    NotificationRequestDTO.builder()
                            .patientId(a.getPatientId().longValue())
                            .doctorId(a.getDoctorId().longValue())
                            .type(type)
                            .recipientType("BOTH")
                            .appointmentDate(a.getAppointmentDate().toString())
                            .appointmentTime(a.getSlotTime())
                            .build());
        } catch (Exception e) {
            log.warn("Notification failed for appointment {}: {}",
                    a.getAppointmentId(), e.getMessage());
        }
    }
}

package com.cts.hams.notificationservice.service;

import com.cts.hams.notificationservice.client.ProfileClient;
import com.cts.hams.notificationservice.dto.*;
import com.cts.hams.notificationservice.entity.Notification;
import com.cts.hams.notificationservice.exception.NotificationNotFoundException;
import com.cts.hams.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

// All business logic lives here
// @Slf4j provides the log object from SLF4J logging framework
// @RequiredArgsConstructor injects all final fields automatically
@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService           emailService;

    // Feign clients — call Patient and Doctor services via Eureka

    private final ProfileClient profileClient;

    @Override
    public NotificationResponseDTO createNotification(
            NotificationRequestDTO req) {

        log.info("Creating notification | type={} patientId={} doctorId={}",
                req.getType(), req.getPatientId(), req.getDoctorId());

        // Fetch patient details from Patient Service using Feign
        PatientDTO patient = profileClient.getPatientById(req.getPatientId());
        log.debug("Fetched patient: name={}", patient.getName());

        // Fetch doctor details from Doctor Service using Feign
        DoctorDTO doctor = profileClient.getDoctorById(req.getDoctorId());
        log.debug("Fetched doctor: name={}", doctor.getName());

        // Build message to store in DB using fetched names
        String message = buildMessage(req, patient.getName(), doctor.getName());

        // Save notification to DB
        Notification saved = notificationRepository.save(
                NotificationMapper.toEntity(req, message));
        log.info("Notification saved to DB | id={}", saved.getNotificationId());

        // Send emails in background — does not block API response
        sendEmails(req, patient, doctor);

        return NotificationMapper.toResponseDTO(saved);
    }

    // Builds the message stored in the notification table
    private String buildMessage(NotificationRequestDTO req,
                                 String patientName, String doctorName) {
        return switch (req.getType()) {
            case "APPOINTMENT_BOOKED"    ->
                "Appointment confirmed for " + patientName
                + " with Dr. " + doctorName
                + " on " + req.getAppointmentDate()
                + " at " + req.getAppointmentTime();
            case "APPOINTMENT_CANCELLED" ->
                "Appointment for " + patientName
                + " with Dr. " + doctorName
                + " on " + req.getAppointmentDate() + " is cancelled";
            case "APPOINTMENT_REMINDER"  ->
                "Reminder: Appointment for " + patientName
                + " with Dr. " + doctorName
                + " on " + req.getAppointmentDate()
                + " at " + req.getAppointmentTime();
            case "RESCHEDULE_ALERT"      ->
                "Appointment for " + patientName
                + " rescheduled to " + req.getAppointmentDate()
                + " at " + req.getAppointmentTime();
            default -> "New notification for " + patientName;
        };
    }

    // Sends different emails to patient and doctor
    // Patient gets full details, doctor gets minimal info
    private void sendEmails(NotificationRequestDTO req,
                             PatientDTO patient, DoctorDTO doctor) {
        try {
            String subject = emailService.getSubject(req.getType());

            if ("PATIENT".equals(req.getRecipientType())
                    || "BOTH".equals(req.getRecipientType())) {
                emailService.sendEmail(
                        patient.getEmail(), subject,
                        emailService.buildPatientEmailBody(
                                patient.getName(), doctor.getName(),
                                req.getType(), req.getAppointmentDate(),
                                req.getAppointmentTime(), req.getRoomNo()));
            }

            if ("DOCTOR".equals(req.getRecipientType())
                    || "BOTH".equals(req.getRecipientType())) {
                emailService.sendEmail(
                        doctor.getEmail(), subject,
                        emailService.buildDoctorEmailBody(
                                doctor.getName(), patient.getName(),
                                req.getType(), req.getAppointmentDate(),
                                req.getAppointmentTime()));
            }

        } catch (Exception e) {
            // Email failure does NOT affect the saved notification
            log.error("Email sending failed | type={} | reason={}",
                    req.getType(), e.getMessage());
        }
    }

    // ── Patient notifications ──

    @Override
    public List<NotificationResponseDTO> getNotificationsByPatient(Long patientId) {
        log.info("Fetching all notifications for patientId={}", patientId);
        return notificationRepository.findByPatientId(patientId)
                .stream().map(NotificationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationResponseDTO> getUnreadNotifications(Long patientId) {
        log.info("Fetching unread notifications for patientId={}", patientId);
        return notificationRepository.findByPatientIdAndStatus(patientId, "UNREAD")
                .stream().map(NotificationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Long getUnreadCount(Long patientId) {
        return notificationRepository.countByPatientIdAndStatus(patientId, "UNREAD");
    }

    @Override
    public void markAllAsRead(Long patientId) {
        List<Notification> unread = notificationRepository
                .findByPatientIdAndStatus(patientId, "UNREAD");
        if (unread.isEmpty()) return;
        // Batch update — one DB call instead of N individual saves
        unread.forEach(n -> n.setStatus("READ"));
        notificationRepository.saveAll(unread);
        log.info("Marked {} notifications as READ for patientId={}", unread.size(), patientId);
    }

    // ── Doctor notifications ──

    @Override
    public List<NotificationResponseDTO> getNotificationsByDoctor(Long doctorId) {
        log.info("Fetching all notifications for doctorId={}", doctorId);
        return notificationRepository.findByDoctorId(doctorId)
                .stream().map(NotificationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationResponseDTO> getUnreadNotificationsForDoctor(Long doctorId) {
        return notificationRepository.findByDoctorIdAndStatus(doctorId, "UNREAD")
                .stream().map(NotificationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Long getUnreadCountForDoctor(Long doctorId) {
        return notificationRepository.countByDoctorIdAndStatus(doctorId, "UNREAD");
    }

    @Override
    public void markAllAsReadForDoctor(Long doctorId) {
        List<Notification> unread = notificationRepository
                .findByDoctorIdAndStatus(doctorId, "UNREAD");
        if (unread.isEmpty()) return;
        unread.forEach(n -> n.setStatus("READ"));
        notificationRepository.saveAll(unread);
        log.info("Marked {} notifications as READ for doctorId={}", unread.size(), doctorId);
    }

    // ── Common ──

    @Override
    public NotificationResponseDTO markAsRead(Long notificationId) {
        // Throws 404 if notification ID does not exist
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));
        n.setStatus("READ");
        log.info("Notification {} marked as READ", notificationId);
        return NotificationMapper.toResponseDTO(notificationRepository.save(n));
    }

    @Override
    public void deleteNotification(Long notificationId) {
        if (!notificationRepository.existsById(notificationId)) {
            throw new NotificationNotFoundException(notificationId);
        }
        notificationRepository.deleteById(notificationId);
        log.info("Notification {} deleted", notificationId);
    }

    @Override
    public List<NotificationResponseDTO> getAllNotifications() {
        // Admin only — returns all notifications across all patients and doctors
        log.info("Admin fetching all notifications");
        return notificationRepository.findAll()
                .stream().map(NotificationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
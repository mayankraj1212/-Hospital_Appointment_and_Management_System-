package com.cts.hams.as.service;

import com.cts.hams.as.client.NotificationClient;
import com.cts.hams.as.client.SlotClient;
import com.cts.hams.as.dto.*;
import com.cts.hams.as.entity.Appointment;
import com.cts.hams.as.enums.AppointmentStatus;
import com.cts.hams.as.exception.AppointmentNotFoundException;
import com.cts.hams.as.exception.SlotUnavailableException;
import com.cts.hams.as.repository.AppointmentRepository;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private SlotClient            slotClient;
    @Mock private NotificationClient    notificationClient;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    // shared constants
    private static final int       PATIENT_ID = 10;
    private static final int       DOCTOR_ID  = 20;
    private static final int       APPT_ID    = 100;
    private static final int       SLOT_ID    = 1;
    private static final LocalDate APPT_DATE  = LocalDate.of(2026, 5, 1);

    private AppointmentRequestDTO request;
    private Appointment           savedAppointment;

    @BeforeEach
    void setUp() {
        request = AppointmentRequestDTO.builder()
                .patientId(PATIENT_ID)
                .patientName("Alice")
                .doctorId(DOCTOR_ID)
                .doctorName("Dr. Smith")
                .department("Cardiology")
                .appointmentDate(APPT_DATE)
                .slotId(SLOT_ID)
                .slotTime("10:00")
                .build();

        savedAppointment = Appointment.builder()
                .appointmentId(APPT_ID)
                .patientId(PATIENT_ID)
                .patientName("Alice")
                .doctorId(DOCTOR_ID)
                .doctorName("Dr. Smith")
                .department("Cardiology")
                .slotId(SLOT_ID)
                .slotTime("10:00")
                .appointmentDate(APPT_DATE)
                .status(AppointmentStatus.SCHEDULED)
                .build();
    }

    // ─── BOOK ────────────────────────────────────────────────────────────────

    /**
     * Happy path: slot is available (bookSlot succeeds), no duplicate on same day.
     * Booking service must call bookSlot() and save the appointment.
     */
    @Test
    void bookAppointment_Success_returnsScheduledAppointment() {
        when(appointmentRepository.existsByPatientIdAndAppointmentDateAndStatus(
                PATIENT_ID, APPT_DATE, AppointmentStatus.SCHEDULED)).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);

        AppointmentResponseDTO resp = appointmentService.bookAppointment(request);

        assertThat(resp.getAppointmentId()).isEqualTo(APPT_ID);
        assertThat(resp.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
        assertThat(resp.getMessage()).contains("Dr. Smith");
        assertThat(resp.getMessage()).contains("10:00");

        verify(slotClient).bookSlot(SLOT_ID, PATIENT_ID);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    /**
     * One-per-day rule: patient already has a SCHEDULED appointment on the same date.
     * Must throw before touching the slot service.
     */
    @Test
    void bookAppointment_DuplicateSameDay_throwsWithoutCallingSlotService() {
        when(appointmentRepository.existsByPatientIdAndAppointmentDateAndStatus(
                PATIENT_ID, APPT_DATE, AppointmentStatus.SCHEDULED)).thenReturn(true);

        assertThatThrownBy(() -> appointmentService.bookAppointment(request))
                .isInstanceOf(SlotUnavailableException.class)
                .hasMessageContaining("already have an appointment");

        verify(slotClient, never()).bookSlot(anyInt(), anyInt());
        verify(appointmentRepository, never()).save(any());
    }

    /**
     * Slot is already booked — bookSlot() throws FeignException (404 / conflict).
     * Appointment must NOT be saved.
     */
    @Test
    void bookAppointment_SlotUnavailable_throwsSlotUnavailableException() {
        when(appointmentRepository.existsByPatientIdAndAppointmentDateAndStatus(
                PATIENT_ID, APPT_DATE, AppointmentStatus.SCHEDULED)).thenReturn(false);
        doThrow(feignNotFound()).when(slotClient).bookSlot(SLOT_ID, PATIENT_ID);

        assertThatThrownBy(() -> appointmentService.bookAppointment(request))
                .isInstanceOf(SlotUnavailableException.class)
                .hasMessageContaining("not available");

        verify(appointmentRepository, never()).save(any());
    }

    /**
     * Slot service is completely down — bookSlot() throws a 503 FeignException.
     * Must still surface as SlotUnavailableException (not a 500).
     */
    @Test
    void bookAppointment_SlotServiceDown_throwsSlotUnavailableException() {
        when(appointmentRepository.existsByPatientIdAndAppointmentDateAndStatus(
                PATIENT_ID, APPT_DATE, AppointmentStatus.SCHEDULED)).thenReturn(false);
        doThrow(feignServiceUnavailable()).when(slotClient).bookSlot(SLOT_ID, PATIENT_ID);

        assertThatThrownBy(() -> appointmentService.bookAppointment(request))
                .isInstanceOf(SlotUnavailableException.class);

        verify(appointmentRepository, never()).save(any());
    }

    /**
     * Notification service is down — booking must still succeed (best-effort notification).
     */
    @Test
    void bookAppointment_NotificationDown_doesNotBlockBooking() {
        when(appointmentRepository.existsByPatientIdAndAppointmentDateAndStatus(
                PATIENT_ID, APPT_DATE, AppointmentStatus.SCHEDULED)).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);
        doThrow(feignServiceUnavailable()).when(notificationClient).sendNotification(any());

        AppointmentResponseDTO resp = appointmentService.bookAppointment(request);

        assertThat(resp.getAppointmentId()).isEqualTo(APPT_ID);
        assertThat(resp.getMessage()).contains("Dr. Smith");
    }

    // ─── CANCEL ──────────────────────────────────────────────────────────────

    @Test
    void cancelAppointment_Success_releasesSlotAndReturnsMessage() {
        when(appointmentRepository.findById(APPT_ID)).thenReturn(Optional.of(savedAppointment));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);

        AppointmentResponseDTO resp = appointmentService.cancelAppointment(APPT_ID);

        assertThat(resp.getMessage()).contains("cancelled");
        verify(slotClient).cancelSlot(SLOT_ID, PATIENT_ID);
    }

    @Test
    void cancelAppointment_AlreadyCancelled_throwsIllegalState() {
        savedAppointment.setStatus(AppointmentStatus.CANCELLED);
        when(appointmentRepository.findById(APPT_ID)).thenReturn(Optional.of(savedAppointment));

        assertThatThrownBy(() -> appointmentService.cancelAppointment(APPT_ID))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cancelAppointment_NotFound_throwsAppointmentNotFound() {
        when(appointmentRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> appointmentService.cancelAppointment(999))
                .isInstanceOf(AppointmentNotFoundException.class);
    }

    // ─── RESCHEDULE ──────────────────────────────────────────────────────────

    /**
     * Reschedule to a new slot on a different date — must lock new slot, release old slot.
     */
    @Test
    void rescheduleAppointment_Success_swapsSlotAndReturnsMessage() {
        LocalDate newDate = LocalDate.of(2026, 5, 2);

        when(appointmentRepository.findById(APPT_ID)).thenReturn(Optional.of(savedAppointment));
        when(appointmentRepository.existsByPatientIdAndAppointmentDateAndStatusAndAppointmentIdNot(
                PATIENT_ID, newDate, AppointmentStatus.SCHEDULED, APPT_ID)).thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);

        RescheduleRequestDTO req = new RescheduleRequestDTO();
        req.setNewSlotId(2);
        req.setNewDate(newDate);

        AppointmentResponseDTO resp = appointmentService.rescheduleAppointment(APPT_ID, req);

        assertThat(resp.getMessage()).contains("rescheduled");
        verify(slotClient).bookSlot(2, PATIENT_ID);          // new slot locked
        verify(slotClient).cancelSlot(anyInt(), anyInt());    // old slot released
    }

    /**
     * New slot is unavailable — bookSlot throws. Must surface as SlotUnavailableException.
     */
    @Test
    void rescheduleAppointment_NewSlotUnavailable_throwsSlotUnavailableException() {
        when(appointmentRepository.findById(APPT_ID)).thenReturn(Optional.of(savedAppointment));
        when(appointmentRepository.existsByPatientIdAndAppointmentDateAndStatusAndAppointmentIdNot(
                PATIENT_ID, APPT_DATE, AppointmentStatus.SCHEDULED, APPT_ID)).thenReturn(false);
        doThrow(feignNotFound()).when(slotClient).bookSlot(2, PATIENT_ID);

        RescheduleRequestDTO req = new RescheduleRequestDTO();
        req.setNewSlotId(2);
        // newDate intentionally null → targetDate falls back to existing APPT_DATE

        assertThatThrownBy(() -> appointmentService.rescheduleAppointment(APPT_ID, req))
                .isInstanceOf(SlotUnavailableException.class);
    }

    // ─── READ ────────────────────────────────────────────────────────────────

    @Test
    void getAppointmentById_Found_returnsResponse() {
        when(appointmentRepository.findById(APPT_ID)).thenReturn(Optional.of(savedAppointment));

        AppointmentResponseDTO resp = appointmentService.getAppointmentById(APPT_ID);

        assertThat(resp.getAppointmentId()).isEqualTo(APPT_ID);
        assertThat(resp.getPatientName()).isEqualTo("Alice");
    }

    @Test
    void getAppointmentById_NotFound_throwsAppointmentNotFound() {
        when(appointmentRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> appointmentService.getAppointmentById(999))
                .isInstanceOf(AppointmentNotFoundException.class);
    }

    @Test
    void getAppointmentsByPatient_returnsMappedList() {
        when(appointmentRepository.findByPatientId(PATIENT_ID))
                .thenReturn(List.of(savedAppointment));

        assertThat(appointmentService.getAppointmentsByPatient(PATIENT_ID)).hasSize(1);
    }

    @Test
    void getAppointmentsByDoctor_returnsMappedList() {
        when(appointmentRepository.findByDoctorId(DOCTOR_ID))
                .thenReturn(List.of(savedAppointment));

        assertThat(appointmentService.getAppointmentsByDoctor(DOCTOR_ID)).hasSize(1);
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private FeignException.NotFound feignNotFound() {
        return new FeignException.NotFound(
                "Not Found",
                Request.create(Request.HttpMethod.PUT, "/api/slots/1/1/book",
                        Collections.emptyMap(), null, new RequestTemplate()),
                null,
                Collections.emptyMap());
    }

    private FeignException feignServiceUnavailable() {
        return new FeignException.ServiceUnavailable(
                "Service Unavailable",
                Request.create(Request.HttpMethod.PUT, "/api/slots/1/1/book",
                        Collections.emptyMap(), null, new RequestTemplate()),
                null,
                Collections.emptyMap());
    }
}

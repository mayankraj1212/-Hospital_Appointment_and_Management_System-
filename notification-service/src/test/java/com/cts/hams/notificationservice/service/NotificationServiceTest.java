package com.cts.hams.notificationservice.service;

import com.cts.hams.notificationservice.client.ProfileClient;
import com.cts.hams.notificationservice.dto.*;
import com.cts.hams.notificationservice.entity.Notification;
import com.cts.hams.notificationservice.exception.NotificationNotFoundException;
import com.cts.hams.notificationservice.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private EmailService emailService;

   

    @Mock
    private ProfileClient profileClient;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    // Common test data
    private NotificationRequestDTO request;
    private Notification notification;
    private PatientDTO patient;
    private DoctorDTO doctor;

    @BeforeEach
    void setUp() {
        // Request DTO used in create notification tests
        request = NotificationRequestDTO.builder()
                .patientId(1L)
                .doctorId(1L)
                .type("APPOINTMENT_BOOKED")
                .recipientType("BOTH")
                .appointmentDate("Apr 10, 2026")
                .appointmentTime("10:00 AM")
                .roomNo("Room 4")
                .build();

        // Notification entity returned from DB
        notification = Notification.builder()
                .notificationId(1L)
                .patientId(1L)
                .doctorId(1L)
                .recipientType("BOTH")
                .message("Appointment confirmed for Harish with Dr. Kumar on Apr 10, 2026 at 10:00 AM")
                .type("APPOINTMENT_BOOKED")
                .status("UNREAD")
                .timestamp(LocalDateTime.now())
                .build();

        // Patient returned by Feign client
        patient = PatientDTO.builder()
                .patientId(1L)
                .name("Harish")
                .email("harish@gmail.com")
                .build();

        // Doctor returned by Feign client
        doctor = DoctorDTO.builder()
                .doctorId(1L)
                .name("Kumar")
                .email("kumar@gmail.com")
                .build();
    }

    // ── 1. Create Notification ──

    @Test
    void testCreateNotification_Success() {
        when(profileClient.getPatientById(1L)).thenReturn(patient);
        when(profileClient.getDoctorById(1L)).thenReturn(doctor);
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

        NotificationResponseDTO response = notificationService.createNotification(request);

        assertNotNull(response);
        assertEquals(1L, response.getNotificationId());
        assertEquals("UNREAD", response.getStatus());
        assertEquals("APPOINTMENT_BOOKED", response.getType());

        // Verify notification was saved to DB
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    // ── 2. Get Notifications by Patient ──

    @Test
    void testGetNotificationsByPatient_Success() {
        when(notificationRepository.findByPatientId(1L)).thenReturn(List.of(notification));

        List<NotificationResponseDTO> result = notificationService.getNotificationsByPatient(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getPatientId());
    }

    // ── 3. Get Unread Notifications for Patient ──

    @Test
    void testGetUnreadNotifications_Success() {
        when(notificationRepository.findByPatientIdAndStatus(1L, "UNREAD"))
                .thenReturn(List.of(notification));

        List<NotificationResponseDTO> result = notificationService.getUnreadNotifications(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("UNREAD", result.get(0).getStatus());
    }

    // ── 4. Get Unread Count for Patient ──

    @Test
    void testGetUnreadCount_Success() {
        when(notificationRepository.countByPatientIdAndStatus(1L, "UNREAD")).thenReturn(3L);

        Long count = notificationService.getUnreadCount(1L);

        assertEquals(3L, count);
    }

    // ── 5. Mark All as Read for Patient ──

    @Test
    void testMarkAllAsRead_Success() {
        when(notificationRepository.findByPatientIdAndStatus(1L, "UNREAD"))
                .thenReturn(List.of(notification));

        notificationService.markAllAsRead(1L);

        // Verify saveAll was called to update status
        verify(notificationRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testMarkAllAsRead_NoUnreadNotifications() {
        when(notificationRepository.findByPatientIdAndStatus(1L, "UNREAD"))
                .thenReturn(List.of());

        notificationService.markAllAsRead(1L);

        // saveAll should NOT be called if no unread notifications
        verify(notificationRepository, never()).saveAll(anyList());
    }

    // ── 6. Mark Single Notification as Read ──

    @Test
    void testMarkAsRead_Success() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

        NotificationResponseDTO response = notificationService.markAsRead(1L);

        assertNotNull(response);
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void testMarkAsRead_NotFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        // Should throw NotificationNotFoundException for invalid ID
        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.markAsRead(99L));
    }

    // ── 7. Delete Notification ──

    @Test
    void testDeleteNotification_Success() {
        when(notificationRepository.existsById(1L)).thenReturn(true);

        notificationService.deleteNotification(1L);

        verify(notificationRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteNotification_NotFound() {
        when(notificationRepository.existsById(99L)).thenReturn(false);

        // Should throw NotificationNotFoundException for invalid ID
        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.deleteNotification(99L));
    }

    // ── 8. Get All Notifications (Admin) ──

    @Test
    void testGetAllNotifications_Success() {
        when(notificationRepository.findAll()).thenReturn(List.of(notification));

        List<NotificationResponseDTO> result = notificationService.getAllNotifications();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ── 9. Get Notifications by Doctor ──

    @Test
    void testGetNotificationsByDoctor_Success() {
        when(notificationRepository.findByDoctorId(1L)).thenReturn(List.of(notification));

        List<NotificationResponseDTO> result = notificationService.getNotificationsByDoctor(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getDoctorId());
    }

    // ── 10. Get Unread Count for Doctor ──

    @Test
    void testGetUnreadCountForDoctor_Success() {
        when(notificationRepository.countByDoctorIdAndStatus(1L, "UNREAD")).thenReturn(2L);

        Long count = notificationService.getUnreadCountForDoctor(1L);

        assertEquals(2L, count);
    }

    // ── 11. Mark All as Read for Doctor ──

    @Test
    void testMarkAllAsReadForDoctor_Success() {
        when(notificationRepository.findByDoctorIdAndStatus(1L, "UNREAD"))
                .thenReturn(List.of(notification));

        notificationService.markAllAsReadForDoctor(1L);

        verify(notificationRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testMarkAllAsReadForDoctor_NoUnreadNotifications() {
        when(notificationRepository.findByDoctorIdAndStatus(1L, "UNREAD"))
                .thenReturn(List.of());

        notificationService.markAllAsReadForDoctor(1L);

        // saveAll should NOT be called if no unread notifications
        verify(notificationRepository, never()).saveAll(anyList());
    }

    // ── 12. Empty List Scenarios ──

    @Test
    void testGetNotificationsByPatient_EmptyList() {
        when(notificationRepository.findByPatientId(1L)).thenReturn(List.of());

        List<NotificationResponseDTO> result =
                notificationService.getNotificationsByPatient(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetNotificationsByDoctor_EmptyList() {
        when(notificationRepository.findByDoctorId(1L)).thenReturn(List.of());

        List<NotificationResponseDTO> result =
                notificationService.getNotificationsByDoctor(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllNotifications_EmptyList() {
        when(notificationRepository.findAll()).thenReturn(List.of());

        List<NotificationResponseDTO> result =
                notificationService.getAllNotifications();

        assertTrue(result.isEmpty());
    }

    // ── 13. All Notification Types ──

    @Test
    void testCreateNotification_Cancelled() {
        request.setType("APPOINTMENT_CANCELLED");
        when(profileClient.getPatientById(1L)).thenReturn(patient);
        when(profileClient.getDoctorById(1L)).thenReturn(doctor);
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

        NotificationResponseDTO response = notificationService.createNotification(request);

        assertNotNull(response);
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void testCreateNotification_Reminder() {
        request.setType("APPOINTMENT_REMINDER");
        when(profileClient.getPatientById(1L)).thenReturn(patient);
        when(profileClient.getDoctorById(1L)).thenReturn(doctor);
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

        NotificationResponseDTO response = notificationService.createNotification(request);

        assertNotNull(response);
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void testCreateNotification_RescheduleAlert() {
        request.setType("RESCHEDULE_ALERT");
        when(profileClient.getPatientById(1L)).thenReturn(patient);
        when(profileClient.getDoctorById(1L)).thenReturn(doctor);
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

        NotificationResponseDTO response = notificationService.createNotification(request);

        assertNotNull(response);
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }
}
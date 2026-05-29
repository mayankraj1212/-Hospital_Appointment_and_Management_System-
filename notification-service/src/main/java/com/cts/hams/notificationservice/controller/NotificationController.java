package com.cts.hams.notificationservice.controller;

import com.cts.hams.notificationservice.dto.CredentialNotificationDTO;
import com.cts.hams.notificationservice.dto.NotificationRequestDTO;
import com.cts.hams.notificationservice.dto.NotificationResponseDTO;
import com.cts.hams.notificationservice.service.EmailService;
import com.cts.hams.notificationservice.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notification API",
        description = "Endpoints for managing patient and doctor notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final EmailService        emailService;

    // ── Credentials email — called by profile-management-service after doctor registration ──

    @Operation(summary = "Send login credentials to a newly registered doctor")
    @PostMapping("/send-credentials")
    public ResponseEntity<String> sendCredentials(
            @Valid @RequestBody CredentialNotificationDTO req) {
        log.info("POST /api/notifications/send-credentials | to={}", req.getEmail());
        emailService.sendEmail(
                req.getEmail(),
                "Your HAMS Login Credentials — Welcome",
                emailService.buildCredentialEmail(req.getDoctorName(), req.getEmail(), req.getPassword())
        );
        return ResponseEntity.ok("Credentials email queued successfully");
    }

    // called by appointment service when appointment event occurs
    @Operation(summary = "Send notification",
            description = "Creates notification and sends email to patient and/or doctor")
    @PostMapping("/send")
    public ResponseEntity<NotificationResponseDTO> send(
            @Valid @RequestBody NotificationRequestDTO req) {
        log.info("POST /api/notifications/send | type={}", req.getType());
        return new ResponseEntity<>(
                notificationService.createNotification(req),
                HttpStatus.CREATED);
    }

    // ── Patient endpoints — role: PATIENT, ADMIN ──

    @Operation(summary = "Get all notifications for a patient")
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<NotificationResponseDTO>> getByPatient(
            @PathVariable Long patientId) {
        return ResponseEntity.ok(
                notificationService.getNotificationsByPatient(patientId));
    }

    @Operation(summary = "Get unread notifications for a patient")
    @GetMapping("/patient/unread/{patientId}")
    public ResponseEntity<List<NotificationResponseDTO>> getUnreadByPatient(
            @PathVariable Long patientId) {
        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(patientId));
    }

    // unread count — used for bell badge on patient navbar
    @Operation(summary = "Get unread notification count for a patient")
    @GetMapping("/patient/unread/count/{patientId}")
    public ResponseEntity<Long> getUnreadCountByPatient(
            @PathVariable Long patientId) {
        return ResponseEntity.ok(
                notificationService.getUnreadCount(patientId));
    }

    @Operation(summary = "Mark all patient notifications as read")
    @PatchMapping("/patient/read-all/{patientId}")
    public ResponseEntity<String> markAllReadForPatient(
            @PathVariable Long patientId) {
        notificationService.markAllAsRead(patientId);
        return ResponseEntity.ok(
                "All notifications marked as read for patientId: " + patientId);
    }

    // ── Doctor endpoints — role: DOCTOR, ADMIN ──

    @Operation(summary = "Get all notifications for a doctor")
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<NotificationResponseDTO>> getByDoctor(
            @PathVariable Long doctorId) {
        return ResponseEntity.ok(
                notificationService.getNotificationsByDoctor(doctorId));
    }

    @Operation(summary = "Get unread notifications for a doctor")
    @GetMapping("/doctor/unread/{doctorId}")
    public ResponseEntity<List<NotificationResponseDTO>> getUnreadByDoctor(
            @PathVariable Long doctorId) {
        return ResponseEntity.ok(
                notificationService.getUnreadNotificationsForDoctor(doctorId));
    }

    // unread count — used for bell badge on doctor navbar
    @Operation(summary = "Get unread notification count for a doctor")
    @GetMapping("/doctor/unread/count/{doctorId}")
    public ResponseEntity<Long> getUnreadCountByDoctor(
            @PathVariable Long doctorId) {
        return ResponseEntity.ok(
                notificationService.getUnreadCountForDoctor(doctorId));
    }

    @Operation(summary = "Mark all doctor notifications as read")
    @PatchMapping("/doctor/read-all/{doctorId}")
    public ResponseEntity<String> markAllReadForDoctor(
            @PathVariable Long doctorId) {
        notificationService.markAllAsReadForDoctor(doctorId);
        return ResponseEntity.ok(
                "All notifications marked as read for doctorId: " + doctorId);
    }

    // ── Common endpoints — role: PATIENT, DOCTOR, ADMIN ──

    @Operation(summary = "Mark a single notification as read")
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponseDTO> markAsRead(
            @PathVariable Long notificationId) {
        return ResponseEntity.ok(
                notificationService.markAsRead(notificationId));
    }

    // ── Admin only endpoints ──

    // admin — delete a notification
    @Operation(summary = "Delete a notification")
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<String> delete(
            @PathVariable Long notificationId) {
        notificationService.deleteNotification(notificationId);
        return ResponseEntity.ok("Notification deleted successfully");
    }

    // admin — view all notifications
    @Operation(summary = "Get all notifications")
    @GetMapping("/all")
    public ResponseEntity<List<NotificationResponseDTO>> getAll() {
        return ResponseEntity.ok(
                notificationService.getAllNotifications());
    }
}
package com.cts.hams.notificationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

// Handles all email sending for the notification service
// @Slf4j provides log — SLF4J is the logging framework used here
// @Async runs sendEmail in a background thread so API response is instant
@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // Toggle to disable email on company WiFi where SMTP port is blocked
    // Set app.email.enabled=false in application.properties
    @Value("${app.email.enabled:true}")
    private boolean emailEnabled;

    // Sends plain text email in a background thread
    // Does not block the main API response thread
    @Async
    public void sendEmail(String toEmail, String subject, String body) {
        if (!emailEnabled) {
            log.warn("Email is disabled. Notification saved to DB only. to={}", toEmail);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromEmail);
            msg.setTo(toEmail);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            log.info("Email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            // Email failure is logged but does not affect the saved notification
            log.error("Email sending failed to: {} | reason: {}", toEmail, e.getMessage());
        }
    }

    // Patient email contains full details — date, time, room, hospital
    public String buildPatientEmailBody(String patientName, String doctorName,
                                         String type, String date,
                                         String time, String roomNo) {
        String intro = switch (type) {
            case "APPOINTMENT_BOOKED"    -> "Your appointment with Dr. " + doctorName + " is confirmed.";
            case "APPOINTMENT_CANCELLED" -> "Your appointment with Dr. " + doctorName + " has been cancelled.";
            case "APPOINTMENT_REMINDER"  -> "Reminder: Upcoming appointment with Dr. " + doctorName + ".";
            case "RESCHEDULE_ALERT"      -> "Your appointment with Dr. " + doctorName + " has been rescheduled.";
            default                      -> "You have a new notification from HAMS.";
        };
        return "Dear " + patientName + ",\n\n"
             + intro + "\n\n"
             + "Appointment Details:\n"
             + "  Date     : " + date   + "\n"
             + "  Time     : " + time   + "\n"
             + "  Room No  : " + roomNo + "\n"
             + "  Hospital : City General Hospital, Chennai\n\n"
             + "Please arrive 10 minutes before your scheduled time.\n\n"
             + "Thank you,\nHAMS Team\nsupport@hams.com";
    }

    // Doctor email contains only patient name, date and time
    // Doctor already knows the room and hospital
    public String buildDoctorEmailBody(String doctorName, String patientName,
                                        String type, String date, String time) {
        String intro = switch (type) {
            case "APPOINTMENT_BOOKED"    -> "New appointment scheduled with patient " + patientName + ".";
            case "APPOINTMENT_CANCELLED" -> "Appointment with patient " + patientName + " has been cancelled.";
            case "APPOINTMENT_REMINDER"  -> "Reminder: Appointment with patient " + patientName + ".";
            case "RESCHEDULE_ALERT"      -> "Appointment with patient " + patientName + " has been rescheduled.";
            default                      -> "You have a new notification from HAMS.";
        };
        return "Dear Dr. " + doctorName + ",\n\n"
             + intro + "\n\n"
             + "  Patient : " + patientName + "\n"
             + "  Date    : " + date        + "\n"
             + "  Time    : " + time        + "\n\n"
             + "Thank you,\nHAMS Team\nsupport@hams.com";
    }

    // Builds login-credentials email body for a new doctor
    public String buildCredentialEmail(String doctorName, String email, String password) {
        return "Dear Dr. " + doctorName + ",\n\n"
             + "Welcome to HAMS — Hospital Appointment Management System.\n"
             + "Your account has been created by the hospital administrator.\n\n"
             + "Your Login Credentials\n"
             + "──────────────────────\n"
             + "  Email    : " + email    + "\n"
             + "  Password : " + password + "\n\n"
             + "Login at: http://localhost:4200\n\n"
             + "For security, please change your password after your first login.\n\n"
             + "Thank you,\nHAMS Administration Team\nsupport@hams.com";
    }

    // Returns email subject based on notification type
    public String getSubject(String type) {
        return switch (type) {
            case "APPOINTMENT_BOOKED"    -> "Appointment Confirmed - HAMS";
            case "APPOINTMENT_CANCELLED" -> "Appointment Cancelled - HAMS";
            case "APPOINTMENT_REMINDER"  -> "Appointment Reminder - HAMS";
            case "RESCHEDULE_ALERT"      -> "Appointment Rescheduled - HAMS";
            default                      -> "Notification from HAMS";
        };
    }
}
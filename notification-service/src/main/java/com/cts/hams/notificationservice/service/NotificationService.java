package com.cts.hams.notificationservice.service;

import com.cts.hams.notificationservice.dto.NotificationRequestDTO;
import com.cts.hams.notificationservice.dto.NotificationResponseDTO;
import java.util.List;

// Interface defines all operations the notification service supports
// Implementation is in NotificationServiceImpl
public interface NotificationService {

    // Called by Appointment Service after any appointment event
    NotificationResponseDTO createNotification(NotificationRequestDTO requestDTO);

    // Patient side
    List<NotificationResponseDTO> getNotificationsByPatient(Long patientId);
    List<NotificationResponseDTO> getUnreadNotifications(Long patientId);
    Long getUnreadCount(Long patientId);
    void markAllAsRead(Long patientId);

    // Doctor side
    List<NotificationResponseDTO> getNotificationsByDoctor(Long doctorId);
    List<NotificationResponseDTO> getUnreadNotificationsForDoctor(Long doctorId);
    Long getUnreadCountForDoctor(Long doctorId);
    void markAllAsReadForDoctor(Long doctorId);

    // Common
    NotificationResponseDTO markAsRead(Long notificationId);
    void deleteNotification(Long notificationId);
    List<NotificationResponseDTO> getAllNotifications();
}
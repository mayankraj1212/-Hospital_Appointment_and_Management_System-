package com.cts.hams.notificationservice.repository;

import com.cts.hams.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

// Spring Data JPA generates all SQL queries automatically
// Method names define the query — no SQL needed
@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Fetch all notifications for a patient
    List<Notification> findByPatientId(Long patientId);

    // Fetch notifications filtered by patient and status
    List<Notification> findByPatientIdAndStatus(Long patientId, String status);

    // Count unread — used for bell badge count on Angular navbar
    Long countByPatientIdAndStatus(Long patientId, String status);

    // Doctor side queries
    List<Notification> findByDoctorId(Long doctorId);
    List<Notification> findByDoctorIdAndStatus(Long doctorId, String status);
    Long countByDoctorIdAndStatus(Long doctorId, String status);
}
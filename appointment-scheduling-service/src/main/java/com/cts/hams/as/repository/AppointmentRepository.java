package com.cts.hams.as.repository;

import com.cts.hams.as.entity.Appointment;
import com.cts.hams.as.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    List<Appointment> findByPatientId(Integer patientId);

    List<Appointment> findByDoctorId(Integer doctorId);

    List<Appointment> findByPatientIdAndStatus(Integer patientId, AppointmentStatus status);

    boolean existsBySlotIdAndStatus(Integer slotId, AppointmentStatus status);

    // One-per-day rule: check if patient already has a SCHEDULED appointment on a date
    boolean existsByPatientIdAndAppointmentDateAndStatus(
            Integer patientId, LocalDate appointmentDate, AppointmentStatus status);

    // Same check for reschedule — excludes the appointment being rescheduled
    boolean existsByPatientIdAndAppointmentDateAndStatusAndAppointmentIdNot(
            Integer patientId, LocalDate appointmentDate, AppointmentStatus status,
            Integer appointmentId);
}

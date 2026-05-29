package com.cts.hams.medical.repository;

import com.cts.hams.medical.model.MedicalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicalHistoryRepository extends JpaRepository<MedicalHistory, Integer> {

    List<MedicalHistory> findByPatientIdOrderByDateOfVisitDesc(Integer patientId);

    List<MedicalHistory> findByDoctorIdOrderByDateOfVisitDesc(Integer doctorId);

    List<MedicalHistory> findByAppointmentId(Integer appointmentId);
}
package com.cts.hams.pm.patientprofile.repository;

import com.cts.hams.pm.patientprofile.model.PatientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PatientProfileRepository extends JpaRepository<PatientProfile, Integer> {
    Optional<PatientProfile> findByUserId(Integer userId);
    boolean existsByUserId(Integer userId);
}
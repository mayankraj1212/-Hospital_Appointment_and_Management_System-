package com.cts.hams.pm.doctorprofile.repository;

import com.cts.hams.pm.doctorprofile.model.Specialisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpecialisationRepository extends JpaRepository<Specialisation, Integer> {

    /**
     * Find a specialisation by name (case-insensitive).
     * Used to auto-resolve specialisationId from departmentName when admin
     * registers a new doctor — the frontend only sends departmentName.
     */
    Optional<Specialisation> findByNameIgnoreCase(String name);
}

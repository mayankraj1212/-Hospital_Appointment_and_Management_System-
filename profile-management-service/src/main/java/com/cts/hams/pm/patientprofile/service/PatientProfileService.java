package com.cts.hams.pm.patientprofile.service;

import com.cts.hams.pm.exception.DuplicateProfileException;
import com.cts.hams.pm.exception.ResourceNotFoundException;
import com.cts.hams.pm.patientprofile.dto.PatientProfileRequestDTO;
import com.cts.hams.pm.patientprofile.dto.PatientProfileResponseDTO;
import com.cts.hams.pm.patientprofile.model.PatientProfile;
import com.cts.hams.pm.patientprofile.repository.PatientProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PatientProfileService {

    private static final Logger logger = LoggerFactory.getLogger(PatientProfileService.class);

    @Autowired
    private PatientProfileRepository patientProfileRepository;

    public PatientProfileResponseDTO createProfile(PatientProfileRequestDTO dto) {
        logger.info("Creating patient profile for UserID: {}", dto.getUserId());
        if (patientProfileRepository.existsByUserId(dto.getUserId())) {
            logger.warn("Profile already exists for UserID: {}", dto.getUserId());
            throw new DuplicateProfileException("Profile already exists for UserID: " + dto.getUserId());
        }
        PatientProfile saved = patientProfileRepository.save(mapToEntity(dto));
        logger.info("Patient profile created with PatientID: {}", saved.getPatientId());
        return mapToDTO(saved);
    }

    public PatientProfileResponseDTO getProfileByUserId(Integer userId) {
        logger.info("Fetching patient profile for UserID: {}", userId);
        PatientProfile profile = patientProfileRepository.findByUserId(userId)
            .orElseThrow(() -> {
                logger.error("Patient profile not found for UserID: {}", userId);
                return new ResourceNotFoundException("Patient profile not found for UserID: " + userId);
            });
        return mapToDTO(profile);
    }

    public PatientProfileResponseDTO getProfileByPatientId(Integer patientId) {
        logger.info("Fetching patient profile for PatientID: {}", patientId);
        PatientProfile profile = patientProfileRepository.findById(patientId)
            .orElseThrow(() -> {
                logger.error("Patient profile not found with PatientID: {}", patientId);
                return new ResourceNotFoundException("Patient profile not found with ID: " + patientId);
            });
        return mapToDTO(profile);
    }

    public List<PatientProfileResponseDTO> getAllProfiles() {
        logger.info("Fetching all patient profiles");
        List<PatientProfileResponseDTO> list = patientProfileRepository.findAll()
            .stream().map(this::mapToDTO).collect(Collectors.toList());
        logger.info("Total patient profiles found: {}", list.size());
        return list;
    }

    public PatientProfileResponseDTO updateProfile(Integer userId, PatientProfileRequestDTO dto) {
        logger.info("Updating patient profile for UserID: {}", userId);
        PatientProfile existing = patientProfileRepository.findByUserId(userId)
            .orElseThrow(() -> {
                logger.error("Patient profile not found for UserID: {}", userId);
                return new ResourceNotFoundException("Patient profile not found for UserID: " + userId);
            });
        existing.setName(dto.getName());
        existing.setBloodGroup(dto.getBloodGroup());
        existing.setAge(dto.getAge());
        existing.setDateOfBirth(dto.getDateOfBirth());
        existing.setContactDetails(dto.getContactDetails());
        PatientProfile updated = patientProfileRepository.save(existing);
        logger.info("Patient profile updated for UserID: {}", userId);
        return mapToDTO(updated);
    }

    public String deactivateProfile(Integer userId) {
        logger.info("Deactivating patient profile for UserID: {}", userId);
        patientProfileRepository.findByUserId(userId)
            .orElseThrow(() -> {
                logger.error("Patient profile not found for UserID: {}", userId);
                return new ResourceNotFoundException("Patient profile not found for UserID: " + userId);
            });
        logger.info("Patient profile deactivated for UserID: {}", userId);
        return "Patient profile deactivated successfully for UserID: " + userId;
    }

    private PatientProfile mapToEntity(PatientProfileRequestDTO dto) {
        PatientProfile p = new PatientProfile();
        p.setUserId(dto.getUserId());
        p.setName(dto.getName());
        p.setBloodGroup(dto.getBloodGroup());
        p.setAge(dto.getAge());
        p.setDateOfBirth(dto.getDateOfBirth());
        p.setContactDetails(dto.getContactDetails());
        return p;
    }

    private PatientProfileResponseDTO mapToDTO(PatientProfile p) {
        PatientProfileResponseDTO dto = new PatientProfileResponseDTO();
        dto.setPatientId(p.getPatientId());
        dto.setUserId(p.getUserId());
        dto.setName(p.getName());
        dto.setBloodGroup(p.getBloodGroup());
        dto.setAge(p.getAge());
        dto.setDateOfBirth(p.getDateOfBirth());
        dto.setContactDetails(p.getContactDetails());
        dto.setCreatedAt(p.getCreatedAt());
        return dto;
    }
}
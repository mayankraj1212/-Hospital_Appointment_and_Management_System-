package com.cts.hams.pm.doctorprofile.service;

import com.cts.hams.pm.exception.DuplicateProfileException;
import com.cts.hams.pm.exception.ResourceNotFoundException;
import com.cts.hams.pm.doctorprofile.dto.DoctorProfileRequestDTO;
import com.cts.hams.pm.doctorprofile.dto.DoctorProfileResponseDTO;
import com.cts.hams.pm.doctorprofile.model.DoctorProfile;
import com.cts.hams.pm.doctorprofile.model.Specialisation;
import com.cts.hams.pm.doctorprofile.repository.DoctorProfileRepository;
import com.cts.hams.pm.doctorprofile.repository.SpecialisationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorProfileService {

    private static final Logger logger = LoggerFactory.getLogger(DoctorProfileService.class);

    @Autowired
    private DoctorProfileRepository doctorProfileRepository;

    @Autowired
    private SpecialisationRepository specialisationRepository;

    public DoctorProfileResponseDTO createProfile(DoctorProfileRequestDTO dto) {
        logger.info("Creating doctor profile for UserID: {}", dto.getUserId());
        if (doctorProfileRepository.existsByUserId(dto.getUserId())) {
            logger.warn("Profile already exists for UserID: {}", dto.getUserId());
            throw new DuplicateProfileException("Profile already exists for UserID: " + dto.getUserId());
        }
        // Auto-resolve specialisationId from departmentName (creates a new
        // Specialisation row if no match) — admin only sends departmentName.
        resolveSpecialisation(dto);
        DoctorProfile saved = doctorProfileRepository.save(mapToEntity(dto));
        logger.info("Doctor profile created with DoctorID: {}", saved.getDoctorId());
        return mapToDTO(saved);
    }

    /**
     * Ensure dto.specialisationId is populated. If the frontend only sent
     * departmentName (the typical case), look it up — and create a row on the
     * fly if it doesn't exist yet. This lets the doctor-registration form
     * work without exposing specialisation IDs to the UI.
     */
    private void resolveSpecialisation(DoctorProfileRequestDTO dto) {
        if (dto.getSpecialisationId() != null) return;
        String deptName = dto.getDepartmentName();
        if (deptName == null || deptName.isBlank()) return;

        Specialisation spec = specialisationRepository.findByNameIgnoreCase(deptName.trim())
                .orElseGet(() -> {
                    logger.info("Auto-creating Specialisation row for department: {}", deptName);
                    Specialisation s = new Specialisation();
                    s.setName(deptName.trim());
                    s.setDescription("Auto-created for department: " + deptName.trim());
                    return specialisationRepository.save(s);
                });
        dto.setSpecialisationId(spec.getSpecialisationId());
    }

    public DoctorProfileResponseDTO getProfileByUserId(Integer userId) {
        logger.info("Fetching doctor profile for UserID: {}", userId);
        DoctorProfile profile = doctorProfileRepository.findByUserId(userId)
            .orElseThrow(() -> {
                logger.error("Doctor profile not found for UserID: {}", userId);
                return new ResourceNotFoundException("Doctor profile not found for UserID: " + userId);
            });
        return mapToDTO(profile);
    }

    public DoctorProfileResponseDTO getProfileByDoctorId(Integer doctorId) {
        logger.info("Fetching doctor profile for DoctorID: {}", doctorId);
        DoctorProfile profile = doctorProfileRepository.findById(doctorId)
            .orElseThrow(() -> {
                logger.error("Doctor profile not found with DoctorID: {}", doctorId);
                return new ResourceNotFoundException("Doctor profile not found with ID: " + doctorId);
            });
        return mapToDTO(profile);
    }

    public List<DoctorProfileResponseDTO> getAllProfiles() {
        logger.info("Fetching all doctor profiles");
        List<DoctorProfileResponseDTO> list = doctorProfileRepository.findAll()
            .stream().map(this::mapToDTO).collect(Collectors.toList());
        logger.info("Total doctor profiles found: {}", list.size());
        return list;
    }

    public DoctorProfileResponseDTO updateProfile(Integer userId, DoctorProfileRequestDTO dto) {
        logger.info("Updating doctor profile for UserID: {}", userId);
        DoctorProfile existing = doctorProfileRepository.findByUserId(userId)
            .orElseThrow(() -> {
                logger.error("Doctor profile not found for UserID: {}", userId);
                return new ResourceNotFoundException("Doctor profile not found for UserID: " + userId);
            });
        // Auto-resolve specialisationId from departmentName (same behaviour as create)
        resolveSpecialisation(dto);
        // Preserve the existing specialisationId if neither id nor department was sent
        if (dto.getSpecialisationId() != null) {
            existing.setSpecialisationId(dto.getSpecialisationId());
        }
        existing.setQualificationLevel(dto.getQualificationLevel());
        if (dto.getFirstName() != null && !dto.getFirstName().isBlank()) {
            existing.setFirstName(dto.getFirstName());
            existing.setLastName(dto.getLastName() != null ? dto.getLastName() : "");
            existing.setName(dto.getFirstName() + (dto.getLastName() != null ? " " + dto.getLastName() : ""));
        } else if (dto.getName() != null) {
            existing.setName(dto.getName());
        }
        if (dto.getDepartmentName() != null) existing.setDepartmentName(dto.getDepartmentName());
        if (dto.getVisitDaysPerWeek() != null) existing.setVisitDaysPerWeek(dto.getVisitDaysPerWeek());
        if (dto.getConsultationStartTime() != null) existing.setConsultationStartTime(dto.getConsultationStartTime());
        if (dto.getConsultationEndTime() != null) existing.setConsultationEndTime(dto.getConsultationEndTime());
        existing.setExperience(dto.getExperience());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setEmail(dto.getEmail());
        existing.setIsEmployed(dto.getIsEmployed());
        existing.setEmploymentEndDate(dto.getEmploymentEndDate());
        DoctorProfile updated = doctorProfileRepository.save(existing);
        logger.info("Doctor profile updated for UserID: {}", userId);
        return mapToDTO(updated);
    }

    public String deactivateProfile(Integer userId) {
        logger.info("Deactivating doctor profile for UserID: {}", userId);
        DoctorProfile profile = doctorProfileRepository.findByUserId(userId)
            .orElseThrow(() -> {
                logger.error("Doctor profile not found for UserID: {}", userId);
                return new ResourceNotFoundException("Doctor profile not found for UserID: " + userId);
            });
        profile.setIsEmployed(false);
        doctorProfileRepository.save(profile);
        logger.info("Doctor profile deactivated for UserID: {}", userId);
        return "Doctor profile deactivated successfully for UserID: " + userId;
    }

    private DoctorProfile mapToEntity(DoctorProfileRequestDTO dto) {
        DoctorProfile d = new DoctorProfile();
        d.setUserId(dto.getUserId());
        d.setSpecialisationId(dto.getSpecialisationId());
        d.setQualificationLevel(dto.getQualificationLevel());

        // Support both split name (firstName+lastName) and single name
        if (dto.getFirstName() != null && !dto.getFirstName().isBlank()) {
            d.setFirstName(dto.getFirstName());
            d.setLastName(dto.getLastName() != null ? dto.getLastName() : "");
            d.setName(dto.getFirstName() + (dto.getLastName() != null ? " " + dto.getLastName() : ""));
        } else {
            d.setName(dto.getName());
        }

        d.setDepartmentName(dto.getDepartmentName());
        d.setGeneratedPassword(dto.getGeneratedPassword());
        d.setExperience(dto.getExperience());
        d.setPhoneNumber(dto.getPhoneNumber());
        d.setEmail(dto.getEmail());
        d.setVisitDaysPerWeek(dto.getVisitDaysPerWeek());
        d.setConsultationStartTime(dto.getConsultationStartTime());
        d.setConsultationEndTime(dto.getConsultationEndTime());
        d.setIsEmployed(dto.getIsEmployed() != null ? dto.getIsEmployed() : true);
        d.setEmploymentEndDate(dto.getEmploymentEndDate());
        return d;
    }

    private DoctorProfileResponseDTO mapToDTO(DoctorProfile d) {
        DoctorProfileResponseDTO dto = new DoctorProfileResponseDTO();
        dto.setDoctorId(d.getDoctorId());
        dto.setUserId(d.getUserId());
        dto.setSpecialisationId(d.getSpecialisationId());
        if (d.getSpecialisationId() != null) {
            specialisationRepository.findById(d.getSpecialisationId())
                .ifPresent(spec -> dto.setSpecialisationName(spec.getName()));
        }
        dto.setQualificationLevel(d.getQualificationLevel());
        dto.setFirstName(d.getFirstName());
        dto.setLastName(d.getLastName());
        dto.setName(d.getName());
        dto.setDepartmentName(d.getDepartmentName());
        // Derive specialisationName from departmentName if no specialisation in DB
        if (dto.getSpecialisationName() == null && d.getDepartmentName() != null) {
            dto.setSpecialisationName(d.getDepartmentName());
        }
        dto.setGeneratedPassword(d.getGeneratedPassword());
        dto.setExperience(d.getExperience());
        dto.setPhoneNumber(d.getPhoneNumber());
        dto.setEmail(d.getEmail());
        dto.setVisitDaysPerWeek(d.getVisitDaysPerWeek());
        dto.setConsultationStartTime(d.getConsultationStartTime());
        dto.setConsultationEndTime(d.getConsultationEndTime());
        dto.setIsEmployed(d.getIsEmployed());
        dto.setEmploymentEndDate(d.getEmploymentEndDate());
        dto.setCreatedAt(d.getCreatedAt());
        return dto;
    }
}
package com.cts.hams.pm.doctorprofile;

import com.cts.hams.pm.exception.DuplicateProfileException;
import com.cts.hams.pm.exception.ResourceNotFoundException;
import com.cts.hams.pm.doctorprofile.dto.DoctorProfileRequestDTO;
import com.cts.hams.pm.doctorprofile.dto.DoctorProfileResponseDTO;
import com.cts.hams.pm.doctorprofile.model.DoctorProfile;
import com.cts.hams.pm.doctorprofile.repository.DoctorProfileRepository;
import com.cts.hams.pm.doctorprofile.repository.SpecialisationRepository;
import com.cts.hams.pm.doctorprofile.service.DoctorProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DoctorProfileServiceTest {

    @Mock
    private DoctorProfileRepository doctorProfileRepository;

    @Mock
    private SpecialisationRepository specialisationRepository;

    @InjectMocks
    private DoctorProfileService doctorProfileService;

    private DoctorProfile doctor;
    private DoctorProfileRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        doctor = new DoctorProfile();
        doctor.setDoctorId(1);
        doctor.setUserId(2);
        doctor.setName("Dr. Priya");
        doctor.setSpecialisationId(1);
        doctor.setQualificationLevel("MD");
        doctor.setExperience(10);
        doctor.setPhoneNumber("9876500000");
        doctor.setEmail("priya@hospital.com");
        doctor.setIsEmployed(true);

        requestDTO = new DoctorProfileRequestDTO();
        requestDTO.setUserId(2);
        requestDTO.setName("Dr. Priya");
        requestDTO.setSpecialisationId(1);
        requestDTO.setQualificationLevel("MD");
        requestDTO.setExperience(10);
        requestDTO.setPhoneNumber("9876500000");
        requestDTO.setEmail("priya@hospital.com");
        requestDTO.setIsEmployed(true);
    }

    @Test
    void createProfile_Success() {
        when(doctorProfileRepository.existsByUserId(2)).thenReturn(false);
        when(doctorProfileRepository.save(any())).thenReturn(doctor);
        DoctorProfileResponseDTO response = doctorProfileService.createProfile(requestDTO);
        assertNotNull(response);
        assertEquals("Dr. Priya", response.getName());
        verify(doctorProfileRepository, times(1)).save(any());
    }

    @Test
    void createProfile_DuplicateProfile_ThrowsException() {
        when(doctorProfileRepository.existsByUserId(2)).thenReturn(true);
        assertThrows(DuplicateProfileException.class, () ->
            doctorProfileService.createProfile(requestDTO));
        verify(doctorProfileRepository, never()).save(any());
    }

    @Test
    void getProfileByUserId_Success() {
        when(doctorProfileRepository.findByUserId(2)).thenReturn(Optional.of(doctor));
        DoctorProfileResponseDTO response = doctorProfileService.getProfileByUserId(2);
        assertNotNull(response);
        assertEquals("Dr. Priya", response.getName());
    }

    @Test
    void getProfileByUserId_NotFound_ThrowsException() {
        when(doctorProfileRepository.findByUserId(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
            doctorProfileService.getProfileByUserId(99));
    }

    @Test
    void getAllProfiles_Success() {
        when(doctorProfileRepository.findAll()).thenReturn(List.of(doctor));
        List<DoctorProfileResponseDTO> profiles = doctorProfileService.getAllProfiles();
        assertNotNull(profiles);
        assertEquals(1, profiles.size());
    }

    @Test
    void updateProfile_Success() {
        when(doctorProfileRepository.findByUserId(2)).thenReturn(Optional.of(doctor));
        when(doctorProfileRepository.save(any())).thenReturn(doctor);
        DoctorProfileResponseDTO response = doctorProfileService.updateProfile(2, requestDTO);
        assertNotNull(response);
        assertEquals("Dr. Priya", response.getName());
    }

    @Test
    void updateProfile_NotFound_ThrowsException() {
        when(doctorProfileRepository.findByUserId(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
            doctorProfileService.updateProfile(99, requestDTO));
    }

    @Test
    void deactivateProfile_Success() {
        when(doctorProfileRepository.findByUserId(2)).thenReturn(Optional.of(doctor));
        String result = doctorProfileService.deactivateProfile(2);
        assertTrue(result.contains("deactivated successfully"));
    }

    @Test
    void deactivateProfile_NotFound_ThrowsException() {
        when(doctorProfileRepository.findByUserId(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
            doctorProfileService.deactivateProfile(99));
    }
}
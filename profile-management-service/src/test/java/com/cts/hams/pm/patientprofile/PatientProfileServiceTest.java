package com.cts.hams.pm.patientprofile;

import com.cts.hams.pm.exception.DuplicateProfileException;
import com.cts.hams.pm.exception.ResourceNotFoundException;
import com.cts.hams.pm.patientprofile.dto.PatientProfileRequestDTO;
import com.cts.hams.pm.patientprofile.dto.PatientProfileResponseDTO;
import com.cts.hams.pm.patientprofile.model.PatientProfile;
import com.cts.hams.pm.patientprofile.repository.PatientProfileRepository;
import com.cts.hams.pm.patientprofile.service.PatientProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PatientProfileServiceTest {

    @Mock
    private PatientProfileRepository patientProfileRepository;

    @InjectMocks
    private PatientProfileService patientProfileService;

    private PatientProfile patient;
    private PatientProfileRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        patient = new PatientProfile();
        patient.setPatientId(1);
        patient.setUserId(1);
        patient.setName("Ravi Kumar");
        patient.setBloodGroup("O+");
        patient.setAge(28);
        patient.setDateOfBirth(LocalDate.of(1995, 6, 15));
        patient.setContactDetails("9876543210");

        requestDTO = new PatientProfileRequestDTO();
        requestDTO.setUserId(1);
        requestDTO.setName("Ravi Kumar");
        requestDTO.setBloodGroup("O+");
        requestDTO.setAge(28);
        requestDTO.setDateOfBirth(LocalDate.of(1995, 6, 15));
        requestDTO.setContactDetails("9876543210");
    }

    @Test
    void createProfile_Success() {
        when(patientProfileRepository.existsByUserId(1)).thenReturn(false);
        when(patientProfileRepository.save(any())).thenReturn(patient);
        PatientProfileResponseDTO response = patientProfileService.createProfile(requestDTO);
        assertNotNull(response);
        assertEquals("Ravi Kumar", response.getName());
        assertEquals("O+", response.getBloodGroup());
        verify(patientProfileRepository, times(1)).save(any());
    }

    @Test
    void createProfile_DuplicateProfile_ThrowsException() {
        when(patientProfileRepository.existsByUserId(1)).thenReturn(true);
        assertThrows(DuplicateProfileException.class, () ->
            patientProfileService.createProfile(requestDTO));
        verify(patientProfileRepository, never()).save(any());
    }

    @Test
    void getProfileByUserId_Success() {
        when(patientProfileRepository.findByUserId(1)).thenReturn(Optional.of(patient));
        PatientProfileResponseDTO response = patientProfileService.getProfileByUserId(1);
        assertNotNull(response);
        assertEquals(1, response.getUserId());
        assertEquals("Ravi Kumar", response.getName());
    }

    @Test
    void getProfileByUserId_NotFound_ThrowsException() {
        when(patientProfileRepository.findByUserId(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
            patientProfileService.getProfileByUserId(99));
    }

    @Test
    void getAllProfiles_Success() {
        when(patientProfileRepository.findAll()).thenReturn(List.of(patient));
        List<PatientProfileResponseDTO> profiles = patientProfileService.getAllProfiles();
        assertNotNull(profiles);
        assertEquals(1, profiles.size());
    }

    @Test
    void updateProfile_Success() {
        when(patientProfileRepository.findByUserId(1)).thenReturn(Optional.of(patient));
        when(patientProfileRepository.save(any())).thenReturn(patient);
        PatientProfileResponseDTO response = patientProfileService.updateProfile(1, requestDTO);
        assertNotNull(response);
        assertEquals("Ravi Kumar", response.getName());
    }

    @Test
    void updateProfile_NotFound_ThrowsException() {
        when(patientProfileRepository.findByUserId(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
            patientProfileService.updateProfile(99, requestDTO));
    }

    @Test
    void deactivateProfile_Success() {
        when(patientProfileRepository.findByUserId(1)).thenReturn(Optional.of(patient));
        String result = patientProfileService.deactivateProfile(1);
        assertTrue(result.contains("deactivated successfully"));
    }

    @Test
    void deactivateProfile_NotFound_ThrowsException() {
        when(patientProfileRepository.findByUserId(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () ->
            patientProfileService.deactivateProfile(99));
    }
}
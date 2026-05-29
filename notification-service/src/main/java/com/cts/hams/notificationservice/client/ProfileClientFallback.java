package com.cts.hams.notificationservice.client;

import com.cts.hams.notificationservice.dto.DoctorDTO;
import com.cts.hams.notificationservice.dto.PatientDTO;
import org.springframework.stereotype.Component;

@Component
public class ProfileClientFallback implements ProfileClient {
    @Override
    public DoctorDTO getDoctorById(Long id) {
        return DoctorDTO.builder()
                .doctorId(id)
                .name("Santhosh")
                .email("santhoshdhananjeyan@gmail.com")
                .build();
    }

    @Override
    public PatientDTO getPatientById(Long id) {
        return PatientDTO.builder()
                .patientId(id)
                .name("Harish")
                .email("harishmuthukumar2nd@gmail.com")
                .build();
    }
}
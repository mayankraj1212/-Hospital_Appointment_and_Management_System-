package com.cts.hams.notificationservice.client;

import com.cts.hams.notificationservice.dto.PatientDTO;
import org.springframework.stereotype.Component;

@Component
public class PatientClientFallback implements PatientClient {
    @Override
    public PatientDTO getPatientById(Long id) {
        return PatientDTO.builder()
                .patientId(id)
                .name("Harish")
                .email("harishmuthukumar2nd@gmail.com")
                .build();
    }
}
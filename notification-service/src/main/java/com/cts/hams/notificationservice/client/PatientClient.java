package com.cts.hams.notificationservice.client;

import com.cts.hams.notificationservice.dto.PatientDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "profile-management-service", contextId = "patientClient", fallback = PatientClientFallback.class)
public interface PatientClient {

    @GetMapping("/api/patient-profiles/{id}")
    PatientDTO getPatientById(@PathVariable("id") Long patientId);
}
package com.cts.hams.notificationservice.client;

import com.cts.hams.notificationservice.dto.DoctorDTO;
import com.cts.hams.notificationservice.dto.PatientDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProfileClientFallbackTest {

    private final ProfileClientFallback fallback = new ProfileClientFallback();

    @Test
    void getDoctorById_returnsFallbackDoctor_withProvidedId() {
        DoctorDTO doc = fallback.getDoctorById(99L);
        assertThat(doc).isNotNull();
        assertThat(doc.getDoctorId()).isEqualTo(99L);
        assertThat(doc.getEmail()).isNotBlank();
    }

    @Test
    void getPatientById_returnsFallbackPatient_withProvidedId() {
        PatientDTO patient = fallback.getPatientById(42L);
        assertThat(patient).isNotNull();
        assertThat(patient.getPatientId()).isEqualTo(42L);
        assertThat(patient.getEmail()).isNotBlank();
    }
}

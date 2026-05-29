package com.cts.hams.medical.service;

import com.cts.hams.medical.dto.MedicalHistoryRequest;
import com.cts.hams.medical.dto.MedicalHistoryResponse;
import com.cts.hams.medical.exception.ResourceNotFoundException;
import com.cts.hams.medical.model.MedicalHistory;
import com.cts.hams.medical.repository.MedicalHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicalHistoryServiceTest {

    @Mock
    private MedicalHistoryRepository historyRepository;

    @InjectMocks
    private MedicalHistoryService historyService;

    private MedicalHistory existing;
    private MedicalHistoryRequest request;

    @BeforeEach
    void setUp() {
        existing = MedicalHistory.builder()
                .historyId(1)
                .patientId(10)
                .doctorId(20)
                .appointmentId(100)
                .symptoms("Fever")
                .diagnosis("Flu")
                .notes("Rest")
                .dateOfVisit(LocalDate.now())
                .build();

        request = MedicalHistoryRequest.builder()
                .patientId(10)
                .doctorId(20)
                .appointmentId(100)
                .symptoms("Fever")
                .diagnosis("Flu")
                .notes("Rest")
                .dateOfVisit(LocalDate.now())
                .build();
    }

    @Test
    void createHistory_persistsAndReturnsResponse() {
        when(historyRepository.save(any(MedicalHistory.class))).thenReturn(existing);

        MedicalHistoryResponse resp = historyService.createHistory(request);

        assertThat(resp.getHistoryId()).isEqualTo(1);
        assertThat(resp.getPatientId()).isEqualTo(10);
        assertThat(resp.getDiagnosis()).isEqualTo("Flu");
    }

    @Test
    void getHistoryById_returnsResponse_whenFound() {
        when(historyRepository.findById(1)).thenReturn(Optional.of(existing));

        MedicalHistoryResponse resp = historyService.getHistoryById(1);

        assertThat(resp.getSymptoms()).isEqualTo("Fever");
    }

    @Test
    void getHistoryById_throws_whenNotFound() {
        when(historyRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> historyService.getHistoryById(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getHistoryByPatientId_returnsList() {
        when(historyRepository.findByPatientIdOrderByDateOfVisitDesc(10))
                .thenReturn(List.of(existing));

        List<MedicalHistoryResponse> list = historyService.getHistoryByPatientId(10);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getPatientId()).isEqualTo(10);
    }

    @Test
    void updateHistory_updatesFields() {
        when(historyRepository.findById(1)).thenReturn(Optional.of(existing));
        when(historyRepository.save(any(MedicalHistory.class))).thenReturn(existing);

        request.setDiagnosis("Updated");
        MedicalHistoryResponse resp = historyService.updateHistory(1, request);

        assertThat(resp).isNotNull();
        verify(historyRepository, times(1)).save(any(MedicalHistory.class));
    }

    @Test
    void deleteHistory_removes_whenFound() {
        when(historyRepository.findById(1)).thenReturn(Optional.of(existing));

        historyService.deleteHistory(1);

        verify(historyRepository, times(1)).delete(existing);
    }

    @Test
    void deleteHistory_throws_whenNotFound() {
        when(historyRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> historyService.deleteHistory(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

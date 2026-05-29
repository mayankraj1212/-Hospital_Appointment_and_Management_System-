package com.cts.hams.medical.service;

import com.cts.hams.medical.client.AppointmentClient;
import com.cts.hams.medical.dto.MedicalDocumentResponse;
import com.cts.hams.medical.dto.MedicalHistoryRequest;
import com.cts.hams.medical.dto.MedicalHistoryResponse;
import com.cts.hams.medical.exception.ResourceNotFoundException;
import com.cts.hams.medical.model.MedicalHistory;
import com.cts.hams.medical.repository.MedicalHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MedicalHistoryService {

    private final MedicalHistoryRepository historyRepository;
    private final AppointmentClient        appointmentClient;

    /**
     * Save medical history and automatically mark the linked appointment as COMPLETED.
     *
     * Flow when doctor clicks "Save History":
     *   1. History record is saved to the database.
     *   2. If an appointmentId was provided, appointment-service is called via Feign
     *      to set the appointment status to COMPLETED.
     *   3. The history save is NEVER rolled back even if step 2 fails.
     */
    public MedicalHistoryResponse createHistory(MedicalHistoryRequest req) {

        MedicalHistory history = MedicalHistory.builder()
                .patientId(req.getPatientId())
                .doctorId(req.getDoctorId())
                .appointmentId(req.getAppointmentId())
                .symptoms(req.getSymptoms())
                .diagnosis(req.getDiagnosis())
                .notes(req.getNotes())
                .followUpDate(req.getFollowUpDate())
                .dateOfVisit(req.getDateOfVisit())
                .build();

        MedicalHistory saved = historyRepository.save(history);
        log.info("Medical history saved | historyId={} patientId={} doctorId={} appointmentId={}",
                saved.getHistoryId(), saved.getPatientId(),
                saved.getDoctorId(), saved.getAppointmentId());

        // Mark the appointment as COMPLETED (best-effort)
        if (saved.getAppointmentId() != null) {
            try {
                appointmentClient.completeAppointment(
                        saved.getAppointmentId(),
                        "hams-gateway",
                        "system",
                        "DOCTOR"
                );
                log.info("Appointment {} marked COMPLETED", saved.getAppointmentId());
            } catch (Exception e) {
                log.warn("Could not complete appointment {} — history saved. Reason: {}",
                        saved.getAppointmentId(), e.getMessage());
            }
        }

        return mapToResponse(saved);
    }

    public MedicalHistoryResponse getHistoryById(Integer historyId) {
        return mapToResponse(historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Medical history not found with ID: " + historyId)));
    }

    public List<MedicalHistoryResponse> getHistoryByPatientId(Integer patientId) {
        return historyRepository
                .findByPatientIdOrderByDateOfVisitDesc(patientId)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<MedicalHistoryResponse> getHistoryByDoctorId(Integer doctorId) {
        return historyRepository
                .findByDoctorIdOrderByDateOfVisitDesc(doctorId)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public MedicalHistoryResponse updateHistory(Integer historyId, MedicalHistoryRequest req) {
        MedicalHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Medical history not found with ID: " + historyId));
        history.setSymptoms(req.getSymptoms());
        history.setDiagnosis(req.getDiagnosis());
        history.setNotes(req.getNotes());
        history.setFollowUpDate(req.getFollowUpDate());
        history.setDateOfVisit(req.getDateOfVisit());
        return mapToResponse(historyRepository.save(history));
    }

    public void deleteHistory(Integer historyId) {
        MedicalHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Medical history not found with ID: " + historyId));
        historyRepository.delete(history);
    }

    public MedicalHistoryResponse mapToResponse(MedicalHistory h) {
        List<MedicalDocumentResponse> docs = null;
        if (h.getDocuments() != null) {
            docs = h.getDocuments().stream()
                    .map(doc -> MedicalDocumentResponse.builder()
                            .documentId(doc.getDocumentId())
                            .historyId(h.getHistoryId())
                            .fileUrl(doc.getFileUrl())
                            .fileType(doc.getFileType())
                            .scanType(doc.getScanType())
                            .uploadedAt(doc.getUploadedAt())
                            .build())
                    .collect(Collectors.toList());
        }
        return MedicalHistoryResponse.builder()
                .historyId(h.getHistoryId())
                .patientId(h.getPatientId())
                .doctorId(h.getDoctorId())
                .appointmentId(h.getAppointmentId())
                .symptoms(h.getSymptoms())
                .diagnosis(h.getDiagnosis())
                .notes(h.getNotes())
                .followUpDate(h.getFollowUpDate())
                .dateOfVisit(h.getDateOfVisit())
                .createdAt(h.getCreatedAt())
                .documents(docs)
                .build();
    }
}

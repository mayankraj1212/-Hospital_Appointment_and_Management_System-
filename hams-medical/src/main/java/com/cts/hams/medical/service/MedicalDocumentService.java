package com.cts.hams.medical.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cts.hams.medical.dto.FileUploadResponse;
import com.cts.hams.medical.dto.MedicalDocumentResponse;
import com.cts.hams.medical.exception.ResourceNotFoundException;
import com.cts.hams.medical.model.MedicalDocument;
import com.cts.hams.medical.model.MedicalHistory;
import com.cts.hams.medical.repository.MedicalDocumentRepository;
import com.cts.hams.medical.repository.MedicalHistoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicalDocumentService {

    private final MedicalDocumentRepository documentRepository;
    private final MedicalHistoryRepository  historyRepository;
    private final FileStorageService        fileStorageService;

    public FileUploadResponse uploadDocument(Integer historyId, MultipartFile file, String scanType) {
        MedicalHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Medical history not found with ID: " + historyId));

        String fileUrl = fileStorageService.storeFile(file);

        MedicalDocument document = MedicalDocument.builder()
                .medicalHistory(history)
                .fileUrl(fileUrl)
                .fileType(file.getContentType())
                .scanType(scanType)
                .build();

        MedicalDocument saved = documentRepository.save(document);

        return FileUploadResponse.builder()
                .documentId(saved.getDocumentId())
                .fileName(file.getOriginalFilename())
                .fileUrl(saved.getFileUrl())
                .fileType(saved.getFileType())
                .scanType(saved.getScanType())
                .message("File uploaded successfully")
                .build();
    }

    public Resource downloadDocument(Integer documentId) {
        MedicalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document not found with ID: " + documentId));
        return fileStorageService.loadFileAsResource(document.getFileUrl());
    }

    public MedicalDocument getDocumentEntity(Integer documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document not found with ID: " + documentId));
    }

    public List<MedicalDocumentResponse> getDocumentsByHistoryId(Integer historyId) {
        historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Medical history not found with ID: " + historyId));

        return documentRepository.findByMedicalHistory_HistoryId(historyId)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void deleteDocument(Integer documentId) {
        MedicalDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document not found with ID: " + documentId));
        fileStorageService.deleteFile(document.getFileUrl());
        documentRepository.delete(document);
    }

    private MedicalDocumentResponse mapToResponse(MedicalDocument d) {
        return MedicalDocumentResponse.builder()
                .documentId(d.getDocumentId())
                .historyId(d.getMedicalHistory().getHistoryId())
                .fileUrl(d.getFileUrl())
                .fileType(d.getFileType())
                .scanType(d.getScanType())
                .uploadedAt(d.getUploadedAt())
                .build();
    }
}
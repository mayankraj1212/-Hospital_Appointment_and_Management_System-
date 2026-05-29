package com.cts.hams.medical.controller;

import com.cts.hams.medical.dto.ApiResponse;
import com.cts.hams.medical.dto.FileUploadResponse;
import com.cts.hams.medical.dto.MedicalDocumentResponse;
import com.cts.hams.medical.model.MedicalDocument;
import com.cts.hams.medical.service.MedicalDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class MedicalDocumentController {

    private final MedicalDocumentService documentService;

    // DOCTOR only — upload a file linked to a history record
    @PostMapping("/upload/{historyId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadDocument(
            @PathVariable Integer historyId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "scanType", defaultValue = "General") String scanType) {

        FileUploadResponse response = documentService.uploadDocument(historyId, file, scanType);
        return ResponseEntity.ok(ApiResponse.success("Document uploaded successfully", response));
    }

    // DOCTOR, PATIENT, ADMIN — download or view a document
    @GetMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT', 'ADMIN')")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Integer documentId) {

        MedicalDocument doc = documentService.getDocumentEntity(documentId);
        Resource resource   = documentService.downloadDocument(documentId);

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(
                    doc.getFileType() != null ? doc.getFileType() : "application/octet-stream");
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    // DOCTOR, PATIENT, ADMIN — list all documents for a history record
    @GetMapping("/history/{historyId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<MedicalDocumentResponse>>> getDocumentsByHistory(
            @PathVariable Integer historyId) {
        return ResponseEntity.ok(
                ApiResponse.success("Documents fetched",
                        documentService.getDocumentsByHistoryId(historyId)));
    }

    // DOCTOR, ADMIN — delete a document (disk + DB)
    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable Integer documentId) {
        documentService.deleteDocument(documentId);
        return ResponseEntity.ok(ApiResponse.success("Document deleted successfully", null));
    }
}
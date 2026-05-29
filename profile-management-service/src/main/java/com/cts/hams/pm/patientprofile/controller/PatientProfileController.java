package com.cts.hams.pm.patientprofile.controller;

import com.cts.hams.pm.patientprofile.dto.PatientProfileRequestDTO;
import com.cts.hams.pm.patientprofile.dto.PatientProfileResponseDTO;
import com.cts.hams.pm.patientprofile.service.PatientProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/patient-profiles")
@CrossOrigin(origins = "*")
@Tag(name = "Patient Profile", description = "APIs for patient profile management")
@SecurityRequirement(name = "Bearer Authentication")
public class PatientProfileController {

    @Autowired
    private PatientProfileService patientProfileService;

    @Operation(summary = "Create patient profile", description = "Creates profile after first login")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Profile created successfully"),
            @ApiResponse(responseCode = "409", description = "Profile already exists"),
            @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    @PostMapping
    public ResponseEntity<PatientProfileResponseDTO> createProfile(
            @Valid @RequestBody PatientProfileRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(patientProfileService.createProfile(dto));
    }

    @Operation(summary = "Get all patient profiles — Admin only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profiles fetched successfully")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @GetMapping
    public ResponseEntity<List<PatientProfileResponseDTO>> getAllProfiles() {
        return ResponseEntity.ok(patientProfileService.getAllProfiles());
    }

    @Operation(summary = "Get patient profile by userId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile found"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN', 'DOCTOR')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<PatientProfileResponseDTO> getProfileByUserId(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(patientProfileService.getProfileByUserId(userId));
    }

    @Operation(summary = "Get patient profile by patientId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile found"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN', 'DOCTOR')")
    @GetMapping("/{patientId}")
    public ResponseEntity<PatientProfileResponseDTO> getProfileByPatientId(
            @PathVariable Integer patientId) {
        return ResponseEntity.ok(patientProfileService.getProfileByPatientId(patientId));
    }

    @Operation(summary = "Update patient profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    @PutMapping("/user/{userId}")
    public ResponseEntity<PatientProfileResponseDTO> updateProfile(
            @PathVariable Integer userId,
            @Valid @RequestBody PatientProfileRequestDTO dto) {
        return ResponseEntity.ok(patientProfileService.updateProfile(userId, dto));
    }

    @Operation(summary = "Deactivate patient account — sets isActive=false")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile deactivated successfully"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    @PutMapping("/user/{userId}/deactivate")
    public ResponseEntity<String> deactivateProfile(@PathVariable Integer userId) {
        return ResponseEntity.ok(patientProfileService.deactivateProfile(userId));
    }
}


package com.cts.hams.pm.doctorprofile.controller;

import com.cts.hams.pm.doctorprofile.dto.DoctorProfileRequestDTO;
import com.cts.hams.pm.doctorprofile.dto.DoctorProfileResponseDTO;
import com.cts.hams.pm.doctorprofile.service.DoctorProfileService;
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
@RequestMapping("/api/doctor-profiles")
@CrossOrigin(origins = "*")
@Tag(name = "Doctor Profile", description = "APIs for doctor profile management")
@SecurityRequirement(name = "Bearer Authentication")
public class DoctorProfileController {

    @Autowired
    private DoctorProfileService doctorProfileService;

    @Operation(summary = "Create doctor profile — Admin only")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Profile created successfully"),
        @ApiResponse(responseCode = "409", description = "Profile already exists"),
        @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @PostMapping
    public ResponseEntity<DoctorProfileResponseDTO> createProfile(
            @Valid @RequestBody DoctorProfileRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(doctorProfileService.createProfile(dto));
    }

    @Operation(summary = "Get all doctor profiles — accessible to all authenticated users")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profiles fetched successfully")
    })
    @GetMapping
    public ResponseEntity<List<DoctorProfileResponseDTO>> getAllProfiles() {
        return ResponseEntity.ok(doctorProfileService.getAllProfiles());
    }

    @Operation(summary = "Get doctor profile by userId")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile found"),
        @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<DoctorProfileResponseDTO> getProfileByUserId(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(doctorProfileService.getProfileByUserId(userId));
    }

    @Operation(summary = "Get doctor profile by doctorId")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile found"),
        @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @GetMapping("/{doctorId}")
    public ResponseEntity<DoctorProfileResponseDTO> getProfileByDoctorId(
            @PathVariable Integer doctorId) {
        return ResponseEntity.ok(doctorProfileService.getProfileByDoctorId(doctorId));
    }

    @Operation(summary = "Update doctor profile")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
        @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @PutMapping("/user/{userId}")
    public ResponseEntity<DoctorProfileResponseDTO> updateProfile(
            @PathVariable Integer userId,
            @Valid @RequestBody DoctorProfileRequestDTO dto) {
        return ResponseEntity.ok(doctorProfileService.updateProfile(userId, dto));
    }

    @Operation(summary = "Deactivate doctor account — sets isActive=false")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile deactivated successfully"),
        @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    @PutMapping("/user/{userId}/deactivate")
    public ResponseEntity<String> deactivateProfile(@PathVariable Integer userId) {
        return ResponseEntity.ok(doctorProfileService.deactivateProfile(userId));
    }
}
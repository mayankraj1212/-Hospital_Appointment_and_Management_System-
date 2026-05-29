package com.cts.hams.pm.doctorprofile.controller;

import com.cts.hams.pm.doctorprofile.dto.SpecialisationResponseDTO;
import com.cts.hams.pm.doctorprofile.model.Specialisation;
import com.cts.hams.pm.doctorprofile.service.SpecialisationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/specialisations")
@CrossOrigin(origins = "*")
@Tag(name = "Specialisation", description = "APIs for doctor specialisation management")
@SecurityRequirement(name = "Bearer Authentication")
public class SpecialisationController {

    @Autowired
    private SpecialisationService specialisationService;

    @Operation(summary = "Get all specialisations")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Specialisations fetched successfully")
    })
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    @GetMapping
    public ResponseEntity<List<SpecialisationResponseDTO>> getAllSpecialisations() {
        return ResponseEntity.ok(specialisationService.getAllSpecialisations());
    }

    @Operation(summary = "Get specialisation by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Specialisation found"),
        @ApiResponse(responseCode = "404", description = "Specialisation not found")
    })
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<SpecialisationResponseDTO> getSpecialisationById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(specialisationService.getSpecialisationById(id));
    }

    @Operation(summary = "Add new specialisation — Admin only")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Specialisation added successfully")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<SpecialisationResponseDTO> addSpecialisation(
            @RequestBody Specialisation specialisation) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(specialisationService.addSpecialisation(specialisation));
    }
}
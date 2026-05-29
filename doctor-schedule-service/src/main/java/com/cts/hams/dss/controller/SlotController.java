package com.cts.hams.dss.controller;

import com.cts.hams.dss.dto.SlotRequestDTO;
import com.cts.hams.dss.dto.SlotResponseDTO;
import com.cts.hams.dss.dto.SlotScheduleRequestDTO;
import com.cts.hams.dss.dto.SlotStatusResponseDTO;
import com.cts.hams.dss.interfaces.SlotServiceInterface;
import com.cts.hams.dss.model.SlotStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/slots")
@Tag(
        name = "Slot APIs",
        description = "APIs for slot creation, booking, holding and blocking"
)

/*
 ✅ Swagger Header Configuration
 These names MUST match OpenApiConfig security schemes
*/
@SecurityRequirement(name = "UserIdHeader")
@SecurityRequirement(name = "RoleHeader")
@SecurityRequirement(name = "GatewayHeader")
public class SlotController {

    private static final Logger log =
            LoggerFactory.getLogger(SlotController.class);

    private final SlotServiceInterface slotService;

    public SlotController(SlotServiceInterface slotService) {
        this.slotService = slotService;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @PostMapping("/generate")
    @Operation(
            summary = "Generate 20-min slots from doctor schedule",
            description = "Admin triggers automatic slot generation based on doctor's visit days and consultation hours"
    )
    public ResponseEntity<List<SlotResponseDTO>> generateScheduleSlots(
            @Valid @RequestBody SlotScheduleRequestDTO request) {

        log.info("Generate schedule slots: doctorId={}", request.getDoctorId());

        List<SlotResponseDTO> response =
                slotService.generateScheduleSlots(request)
                        .stream()
                        .map(SlotResponseDTO::from)
                        .toList();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ===========================
    // CREATE SLOTS (DOCTOR)
    // ===========================
    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping
    @Operation(
            summary = "Create slots",
            description = "Doctor creates multiple slots in a single request"
    )
    public ResponseEntity<List<SlotResponseDTO>> createSlots(
            @Valid @RequestBody SlotRequestDTO request) {

        log.info(
                "Bulk slot creation requested: doctorId={}, date={}, count={}",
                request.getDoctorId(),
                request.getDate(),
                request.getStartTimes().size()
        );

        List<SlotResponseDTO> response =
                slotService.createSlots(
                                request.getDoctorId(),
                                request.getDate(),
                                request.getStartTimes()
                        )
                        .stream()
                        .map(SlotResponseDTO::from)
                        .toList();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ===========================
    // VIEW AVAILABLE SLOTS (PUBLIC)
    // ===========================
    @GetMapping("/{doctorId}")
    @Operation(
            summary = "Get available slots",
            description = "Fetch available slots for a doctor on a given date"
    )
    public ResponseEntity<List<SlotResponseDTO>> getSlots(
            @PathVariable Integer doctorId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        log.debug(
                "Fetching available slots: doctorId={}, date={}",
                doctorId, date
        );

        List<SlotResponseDTO> slots =
                slotService.getAvailableSlots(doctorId, date)
                        .stream()
                        .map(SlotResponseDTO::from)
                        .toList();

        return ResponseEntity.ok(slots);
    }

    // ===========================
    // HOLD SLOT (PATIENT)
    // ===========================
    @PreAuthorize("hasRole('PATIENT')")
    @PutMapping("/{slotId}/hold")
    @Operation(
            summary = "Hold a slot",
            description = "Patient temporarily holds an available slot"
    )
    public ResponseEntity<SlotResponseDTO> holdSlot(
            @PathVariable Integer slotId,
            Authentication authentication) {

        Integer patientId = Integer.valueOf(authentication.getName());

        log.info(
                "Hold slot requested: slotId={}, patientId={}",
                slotId, patientId
        );

        return ResponseEntity.ok(
                SlotResponseDTO.from(
                        slotService.holdSlot(slotId, patientId)
                )
        );
    }

    // ===========================
    // BOOK SLOT (PATIENT)
    // ===========================
    //@PreAuthorize("hasRole('PATIENT')")
    @PutMapping("/{slotId}/{patientId}/book")
    @Operation(
            summary = "Book a slot",
            description = "Patient books a previously held slot"
    )
    public ResponseEntity<SlotResponseDTO> bookSlot(
            @PathVariable Integer slotId,
            @PathVariable Integer patientId) {

        //Integer patientId = Integer.valueOf(authentication.getName());

        log.info(
                "Book slot requested: slotId={}, patientId={}",
                slotId, patientId
        );

        return ResponseEntity.ok(
                SlotResponseDTO.from(
                        slotService.markSlotAsBooked(slotId, patientId)
                )
        );
    }

    // ===========================
    // BLOCK SLOT (DOCTOR)
    // ===========================
    @PreAuthorize("hasRole('DOCTOR')")
    @PutMapping("/{slotId}/block")
    @Operation(
            summary = "Block a slot",
            description = "Doctor blocks a slot from being booked"
    )
    public ResponseEntity<SlotResponseDTO> blockSlot(
            @PathVariable Integer slotId) {

        log.info(
                "Block slot requested: slotId={}",
                slotId
        );

        return ResponseEntity.ok(
                SlotResponseDTO.from(
                        slotService.blockSlot(slotId)
                )
        );
    }

    // ===========================
// CANCEL SLOT (PATIENT)
// ===========================

    @PutMapping("/{slotId}/{patientId}/cancel")
    @Operation(
            summary = "Cancel a slot",
            description = "Patient cancels a booked slot if the slot time has not yet passed"
    )
    public ResponseEntity<SlotResponseDTO> cancelSlot(
            @PathVariable Integer slotId, @PathVariable Integer patientId) {

        //Integer patientId = Integer.valueOf(authentication.getName());

        log.info(
                "Cancel slot requested: slotId={}, patientId={}",
                slotId, patientId
        );

        return ResponseEntity.ok(
                SlotResponseDTO.from(
                        slotService.cancelSlot(slotId)
                )
        );
    }

    // ===========================
// VERIFY SLOT AVAILABILITY (PUBLIC)
// ===========================
    @GetMapping("/{slotId}/status")
    @Operation(
            summary = "Get slot status",
            description = "Returns the current status of a slot (AVAILABLE, HELD, BOOKED, EXPIRED)"
    )
    public ResponseEntity<SlotStatusResponseDTO> getSlotStatus(
            @PathVariable Integer slotId) {

        log.debug("Fetching slot status | slotId={}", slotId);

        SlotStatus status = slotService.getSlotStatus(slotId);

        return ResponseEntity.ok(
                new SlotStatusResponseDTO(slotId, status)
        );
    }

    // ======================================
// FETCH ALL AVAILABLE SLOTS (PUBLIC)
// ======================================
    @GetMapping("/available")
    @Operation(
            summary = "Get all available slots",
            description = "Fetches all future available slots across all doctors"
    )
    public ResponseEntity<List<SlotResponseDTO>> getAllAvailableSlots() {

        log.debug("Fetching all available slots (public)");

        List<SlotResponseDTO> response =
                slotService.getAllAvailableSlots()
                        .stream()
                        .map(SlotResponseDTO::from)
                        .toList();

        log.info("Total available slots returned={}", response.size());

        return ResponseEntity.ok(response);
    }

    // ==================================================
// FETCH AVAILABLE SLOTS BY DOCTOR ID (PUBLIC)
// ==================================================
    @GetMapping("/available/doctor/{doctorId}")
    @Operation(
            summary = "Get available slots by doctor",
            description = "Fetches all future available slots for a specific doctor"
    )
    public ResponseEntity<List<SlotResponseDTO>> getAvailableSlotsByDoctor(
            @PathVariable Integer doctorId) {

        log.debug(
                "Fetching available slots for doctorId={}",
                doctorId
        );

        List<SlotResponseDTO> response =
                slotService.getAllAvailableSlotsByDoctor(doctorId)
                        .stream()
                        .map(SlotResponseDTO::from)
                        .toList();

        log.info(
                "Available slots returned={} for doctorId={}",
                response.size(),
                doctorId
        );

        return ResponseEntity.ok(response);
    }
}
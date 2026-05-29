package com.cts.hams.dss.dto;

import com.cts.hams.dss.model.Slot;
import com.cts.hams.dss.model.SlotStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Schema(description = "Slot response payload")
public class SlotResponseDTO {

    @Schema(example = "501")
    private Integer slotId;

    @Schema(example = "101")
    private Integer doctorId;

    @Schema(example = "2026-05-01")
    private LocalDate date;

    @Schema(example = "09:30")
    private LocalTime startTime;

    @Schema(example = "HELD")
    private SlotStatus status;

    // ✅ NEW: who is holding the slot
    @Schema(example = "301", nullable = true)
    private Integer heldByPatientId;

    // ✅ NEW: hold expiry time
    @Schema(example = "2026-05-01T09:40:00", nullable = true)
    private LocalDateTime holdUntil;

    public SlotResponseDTO() {
    }

    public SlotResponseDTO(
            Integer slotId,
            Integer doctorId,
            LocalDate date,
            LocalTime startTime,
            SlotStatus status,
            Integer heldByPatientId,
            LocalDateTime holdUntil
    ) {
        this.slotId = slotId;
        this.doctorId = doctorId;
        this.date = date;
        this.startTime = startTime;
        this.status = status;
        this.heldByPatientId = heldByPatientId;
        this.holdUntil = holdUntil;
    }

    public static SlotResponseDTO from(Slot slot) {
        return new SlotResponseDTO(
                slot.getSlotId(),
                slot.getDoctorId(),
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getStatus(),
                slot.getHeldByPatientId(),   // ✅ critical for next step
                slot.getHoldUntil()          // ✅ hold timing info
        );
    }
}

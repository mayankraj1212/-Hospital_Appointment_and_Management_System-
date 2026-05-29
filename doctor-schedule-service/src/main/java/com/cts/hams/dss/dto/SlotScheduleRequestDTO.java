package com.cts.hams.dss.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

@Data
public class SlotScheduleRequestDTO {

    @NotNull(message = "Doctor ID is required")
    private Integer doctorId;

    /** Consultation start time, e.g. "09:00" */
    @NotNull(message = "Start time is required")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime consultationStartTime;

    /** Consultation end time, e.g. "17:00" */
    @NotNull(message = "End time is required")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime consultationEndTime;

    /** How many days per week the doctor works (1-7, Mon = day 1) */
    @NotNull
    @Min(1) @Max(7)
    private Integer visitDaysPerWeek;

    /** How many weeks ahead to generate slots (default 8) */
    @Min(1) @Max(52)
    private Integer weeksAhead = 8;
}

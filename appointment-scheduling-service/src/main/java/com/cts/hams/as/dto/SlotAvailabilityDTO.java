package com.cts.hams.as.dto;

import com.cts.hams.as.enums.SlotStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SlotAvailabilityDTO {
    private Integer slotId;
    private SlotStatus status;
}




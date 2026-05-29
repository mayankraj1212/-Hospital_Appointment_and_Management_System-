package com.cts.hams.dss.dto;

import com.cts.hams.dss.model.SlotStatus;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SlotStatusResponseDTO {

    private Integer slotId;
    private SlotStatus status;

    @JsonCreator
    public SlotStatusResponseDTO(
            @JsonProperty("slotId") Integer slotId,
            @JsonProperty("status") SlotStatus status) {
        this.slotId = slotId;
        this.status = status;
    }

    public Integer getSlotId() {
        return slotId;
    }

    public SlotStatus getStatus() {
        return status;
    }
}

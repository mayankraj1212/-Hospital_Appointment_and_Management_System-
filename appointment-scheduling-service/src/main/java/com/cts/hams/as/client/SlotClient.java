package com.cts.hams.as.client;

import com.cts.hams.as.dto.SlotAvailabilityDTO;
import com.cts.hams.as.dto.SlotResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "doctor-schedule-service")
public interface SlotClient {

    @GetMapping("/api/slots/{slotId}/status")
    SlotAvailabilityDTO getSlotStatus(@PathVariable Integer slotId);

    @PutMapping("/api/slots/{slotId}/{patientId}/book")
    SlotResponseDTO bookSlot(@PathVariable Integer slotId,
                             @PathVariable Integer patientId);

    @PutMapping("/api/slots/{slotId}/{patientId}/cancel")
    SlotResponseDTO cancelSlot(@PathVariable Integer slotId,
                               @PathVariable Integer patientId);
}
package com.cts.hams.medical.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Feign client: hams-medical → appointment-service
 * After the doctor saves medical history, this marks the appointment COMPLETED.
 */
@FeignClient(name = "appointment-service", path = "/api/appointments")
public interface AppointmentClient {

    @PutMapping("/{appointmentId}/complete")
    void completeAppointment(
            @PathVariable("appointmentId") Integer appointmentId,
            @RequestHeader("X-Internal-Gateway") String gateway,
            @RequestHeader("X-Auth-User-Id")     String userId,
            @RequestHeader("X-Auth-Role")         String role);
}

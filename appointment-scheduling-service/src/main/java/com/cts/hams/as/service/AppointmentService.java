package com.cts.hams.as.service;

import com.cts.hams.as.dto.AppointmentRequestDTO;
import com.cts.hams.as.dto.AppointmentResponseDTO;
import com.cts.hams.as.dto.RescheduleRequestDTO;
import java.util.List;

public interface AppointmentService {

    AppointmentResponseDTO bookAppointment(AppointmentRequestDTO requestDTO);

    AppointmentResponseDTO rescheduleAppointment(Integer appointmentId, RescheduleRequestDTO req);

    AppointmentResponseDTO cancelAppointment(Integer appointmentId);

    // Called by hams-medical via Feign after doctor saves history
    AppointmentResponseDTO completeAppointment(Integer appointmentId);

    AppointmentResponseDTO getAppointmentById(Integer appointmentId);

    List<AppointmentResponseDTO> getAppointmentsByPatient(Integer patientId);

    List<AppointmentResponseDTO> getAppointmentsByDoctor(Integer doctorId);

    List<AppointmentResponseDTO> getAllAppointments();
}

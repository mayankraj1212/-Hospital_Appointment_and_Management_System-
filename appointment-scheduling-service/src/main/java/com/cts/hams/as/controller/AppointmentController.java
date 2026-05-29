package com.cts.hams.as.controller;

import com.cts.hams.as.dto.AppointmentRequestDTO;
import com.cts.hams.as.dto.AppointmentResponseDTO;
import com.cts.hams.as.dto.RescheduleRequestDTO;
import com.cts.hams.as.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

	private final AppointmentService appointmentService;

	// GET /api/appointments
	@GetMapping
	public ResponseEntity<List<AppointmentResponseDTO>> getAllAppointments() {
		return ResponseEntity.ok(appointmentService.getAllAppointments());
	}

	// POST /api/appointments/book
	@PostMapping("/book")
	public ResponseEntity<AppointmentResponseDTO> bookAppointment(
			@Valid @RequestBody AppointmentRequestDTO requestDTO) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(appointmentService.bookAppointment(requestDTO));
	}

	// PUT /api/appointments/{appointmentId}/reschedule
	@PutMapping("/{appointmentId}/reschedule")
	public ResponseEntity<AppointmentResponseDTO> rescheduleAppointment(
			@PathVariable Integer appointmentId,
			@Valid @RequestBody RescheduleRequestDTO req) {
		return ResponseEntity.ok(appointmentService.rescheduleAppointment(appointmentId, req));
	}

	// PUT /api/appointments/{appointmentId}/cancel
	@PutMapping("/{appointmentId}/cancel")
	public ResponseEntity<AppointmentResponseDTO> cancelAppointment(
			@PathVariable Integer appointmentId) {
		return ResponseEntity.ok(appointmentService.cancelAppointment(appointmentId));
	}

	// PUT /api/appointments/{appointmentId}/complete
	// Called internally by hams-medical after doctor saves history
	@PutMapping("/{appointmentId}/complete")
	public ResponseEntity<AppointmentResponseDTO> completeAppointment(
			@PathVariable Integer appointmentId) {
		return ResponseEntity.ok(appointmentService.completeAppointment(appointmentId));
	}

	// GET /api/appointments/{appointmentId}
	@GetMapping("/{appointmentId}")
	public ResponseEntity<AppointmentResponseDTO> getAppointmentById(
			@PathVariable Integer appointmentId) {
		return ResponseEntity.ok(appointmentService.getAppointmentById(appointmentId));
	}

	// GET /api/appointments/patient/{patientId}
	@GetMapping("/patient/{patientId}")
	public ResponseEntity<List<AppointmentResponseDTO>> getByPatient(
			@PathVariable Integer patientId) {
		return ResponseEntity.ok(appointmentService.getAppointmentsByPatient(patientId));
	}

	// GET /api/appointments/doctor/{doctorId}
	@GetMapping("/doctor/{doctorId}")
	public ResponseEntity<List<AppointmentResponseDTO>> getByDoctor(
			@PathVariable Integer doctorId) {
		return ResponseEntity.ok(appointmentService.getAppointmentsByDoctor(doctorId));
	}
}

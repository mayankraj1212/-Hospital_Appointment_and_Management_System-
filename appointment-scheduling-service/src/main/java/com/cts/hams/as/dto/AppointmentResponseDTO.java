package com.cts.hams.as.dto;

import com.cts.hams.as.enums.AppointmentStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentResponseDTO {

	// Auto generated
	private Integer appointmentId;

	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	private LocalDate appointmentDate;

	// From request
	private Integer patientId;
	private String patientName;
	private Integer doctorId;
	private String doctorName;
	private String department;
	private Integer slotId;
	private String slotTime;

	// Status
	private AppointmentStatus status;

	// Room number derived from doctorId (e.g. OPD-001)
	private String roomNumber;

	// Confirmation message
	private String message;
}
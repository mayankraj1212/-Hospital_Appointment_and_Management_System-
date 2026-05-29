package com.cts.hams.as.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationRequestDTO {

	private Long patientId;
	private Long doctorId;
	private String type;          // APPOINTMENT_BOOKED, APPOINTMENT_CANCELLED, RESCHEDULE_ALERT
	private String recipientType; // PATIENT, DOCTOR, BOTH
	private String appointmentDate;
	private String appointmentTime;
	private String roomNo;
}

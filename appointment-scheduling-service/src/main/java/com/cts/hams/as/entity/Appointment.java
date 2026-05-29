package com.cts.hams.as.entity;

import com.cts.hams.as.enums.AppointmentStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "appointment")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "appointment_id")
	private Integer appointmentId;

	@Column(name = "patient_id", nullable = false)
	private Integer patientId;

	@Column(name = "patient_name", nullable = false, length = 100)
	private String patientName;

	@Column(name = "doctor_id", nullable = false)
	private Integer doctorId;

	@Column(name = "doctor_name", nullable = false, length = 100)
	private String doctorName;

	@Column(name = "department", nullable = false, length = 100)
	private String department;

	@Column(name = "slot_id", nullable = false)
	private Integer slotId;

	@Column(name = "slot_time", nullable = false, length = 20)
	private String slotTime;

	@Column(name = "appointment_date", nullable = false)
	private LocalDate appointmentDate;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private AppointmentStatus status;
}
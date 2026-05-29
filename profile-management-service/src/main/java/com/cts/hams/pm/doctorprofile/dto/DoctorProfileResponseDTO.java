package com.cts.hams.pm.doctorprofile.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorProfileResponseDTO {

    private Integer  doctorId;
    private Integer  userId;
    private Integer  specialisationId;
    private String   specialisationName;
    private String   qualificationLevel;
    private String   firstName;
    private String   lastName;
    private String   name;           // Full name: firstName + " " + lastName
    private String   departmentName;
    private Integer  experience;
    private String   phoneNumber;
    private String   email;
    private Integer  visitDaysPerWeek;
    private String   consultationStartTime;
    private String   consultationEndTime;
    private String   generatedPassword;  // Shown to admin after registration
    private Boolean  isEmployed;
    private LocalDate     employmentEndDate;
    private LocalDateTime createdAt;
}

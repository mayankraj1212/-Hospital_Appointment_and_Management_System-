package com.cts.hams.pm.doctorprofile.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorProfileRequestDTO {

    @NotNull(message = "User ID is required")
    private Integer userId;

    // New split name fields (preferred)
    private String firstName;
    private String lastName;

    // Legacy single name field (still accepted)
    private String name;

    // Department name as free text (replaces specialisationId lookup)
    private String departmentName;

    // Specialisation ID kept optional for backward compatibility
    private Integer specialisationId;

    @NotBlank(message = "Qualification level is required")
    private String qualificationLevel;

    @NotNull(message = "Experience is required")
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experience;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be a valid 10-digit number")
    private String phoneNumber;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    // Schedule configuration
    private Integer visitDaysPerWeek;
    private String  consultationStartTime;  // "HH:mm"
    private String  consultationEndTime;    // "HH:mm"

    // Auto-generated password stored for admin reference / email
    private String generatedPassword;

    private Boolean   isEmployed;
    private LocalDate employmentEndDate;
}

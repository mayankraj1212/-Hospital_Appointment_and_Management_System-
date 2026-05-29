package com.cts.hams.pm.doctorprofile.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "doctor_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "doctor_id")
    private Integer doctorId;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "specialisation_id")
    private Integer specialisationId;

    @Column(name = "qualification_level", length = 100)
    private String qualificationLevel;

    @Column(name = "first_name", length = 60)
    private String firstName;

    @Column(name = "last_name", length = 60)
    private String lastName;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "department_name", length = 100)
    private String departmentName;

    @Column(name = "generated_password", length = 100)
    private String generatedPassword;

    @Column(name = "experience")
    private Integer experience;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "visit_days_per_week")
    private Integer visitDaysPerWeek;

    @Column(name = "consultation_start_time", length = 10)
    private String consultationStartTime;

    @Column(name = "consultation_end_time", length = 10)
    private String consultationEndTime;

    @Column(name = "is_employed")
    private Boolean isEmployed;

    @Column(name = "employment_end_date")
    private LocalDate employmentEndDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
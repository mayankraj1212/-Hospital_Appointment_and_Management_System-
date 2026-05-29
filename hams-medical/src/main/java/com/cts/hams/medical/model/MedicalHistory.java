// ─── MedicalHistory.java ──────────────────────────────────────────────────────
package com.cts.hams.medical.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "MedicalHistory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HistoryID")
    private Integer historyId;

    @Column(name = "PatientID", nullable = false)
    private Integer patientId;

    @Column(name = "DoctorID", nullable = false)
    private Integer doctorId;

    @Column(name = "AppointmentID")
    private Integer appointmentId;

    @Column(name = "Symptoms", columnDefinition = "TEXT")
    private String symptoms;

    @Column(name = "Diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "Notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "FollowUpDate")
    private LocalDate followUpDate;

    @Column(name = "DateOfVisit", nullable = false)
    private LocalDate dateOfVisit;

    @Column(name = "CreatedAt", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "medicalHistory", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MedicalDocument> documents;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

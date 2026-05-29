package com.cts.hams.dss.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(
        name = "slots",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"doctor_id", "slot_date", "start_time"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "slot_id")
    private Integer slotId;

    @NotNull
    @Column(name = "doctor_id", nullable = false)
    private Integer doctorId;

    @NotNull
    @FutureOrPresent(message = "Slot date must be today or in the future")
    @Column(name = "slot_date", nullable = false)
    private LocalDate slotDate;

    @NotNull
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private SlotStatus status;

    /* ===== TEMP HOLD FIELDS ===== */

    @Column(name = "held_by_patient_id")
    private Integer heldByPatientId;

    @Column(name = "hold_until")
    private LocalDateTime holdUntil;

    /* ===== AUDIT ===== */

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = SlotStatus.AVAILABLE;
        }
    }

    /* ===== DERIVED FIELDS ===== */

    @Transient
    public LocalTime getEndTime() {
        return startTime.plusMinutes(30);
    }

    @Transient
    public LocalTime getNextSlotStartTime() {
        return startTime.plusMinutes(40);
    }

    @Transient
    public LocalDateTime getSlotDateTime() {
        return LocalDateTime.of(slotDate, startTime);
    }

}
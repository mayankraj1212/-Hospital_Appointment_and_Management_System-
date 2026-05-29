package com.cts.hams.dss.repository;

import com.cts.hams.dss.model.Slot;
import com.cts.hams.dss.model.SlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Integer> {

	List<Slot> findByDoctorIdAndSlotDateAndStatus(Integer doctorId, LocalDate slotDate, SlotStatus status);


	boolean existsByDoctorIdAndSlotDateAndStartTime(Integer doctorId, LocalDate slotDate, LocalTime startTime);


    List<Slot> findByStatus(SlotStatus status);

    // ✅ NEW
    List<Slot> findByDoctorIdAndStatus(Integer doctorId, SlotStatus status);


    @Modifying
    @Query("UPDATE Slot s SET s.status = 'EXPIRED' " +
            "WHERE (s.slotDate < :today OR " +
            "(s.slotDate = :today AND s.startTime < :nowTime)) " +
            "AND s.status <> 'BOOKED'")
    int expireSlots(@Param("today") LocalDate today, @Param("nowTime") LocalTime nowTime);

}

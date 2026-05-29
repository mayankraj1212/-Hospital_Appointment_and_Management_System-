package com.cts.hams.dss.interfaces;

import com.cts.hams.dss.dto.SlotScheduleRequestDTO;
import com.cts.hams.dss.model.Slot;
import com.cts.hams.dss.model.SlotStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface SlotServiceInterface {


    List<Slot> createSlots(Integer doctorId, LocalDate date, List<LocalTime> startTimes);

    List<Slot> getAvailableSlots(Integer doctorId, LocalDate date);

    Slot blockSlot(Integer slotId);

    Slot holdSlot(Integer slotId, Integer patientId);

    Slot markSlotAsBooked(Integer slotId, Integer userId);

    SlotStatus getSlotStatus(Integer slotId);

    Slot cancelSlot(Integer slotId);

    List<Slot> getAllAvailableSlots();

    List<Slot> getAllAvailableSlotsByDoctor(Integer doctorId);

    List<Slot> generateScheduleSlots(SlotScheduleRequestDTO request);


}

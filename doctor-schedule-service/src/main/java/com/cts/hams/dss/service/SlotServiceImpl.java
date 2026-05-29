package com.cts.hams.dss.service;

import com.cts.hams.dss.dto.SlotScheduleRequestDTO;
import com.cts.hams.dss.exception.*;
import com.cts.hams.dss.interfaces.SlotServiceInterface;
import com.cts.hams.dss.model.Slot;
import com.cts.hams.dss.model.SlotStatus;
import com.cts.hams.dss.repository.SlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class SlotServiceImpl implements SlotServiceInterface {

    private static final Logger log =
            LoggerFactory.getLogger(SlotServiceImpl.class);

    private final SlotRepository slotRepository;

    public SlotServiceImpl(SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }


    @Override
    @Transactional
    public List<Slot> generateScheduleSlots(SlotScheduleRequestDTO req) {
        log.info("Generating schedule slots: doctorId={}, start={}, end={}, daysPerWeek={}, weeks={}",
                req.getDoctorId(), req.getConsultationStartTime(), req.getConsultationEndTime(),
                req.getVisitDaysPerWeek(), req.getWeeksAhead());

        LocalDate today      = LocalDate.now();
        int       weeksAhead = req.getWeeksAhead() != null ? req.getWeeksAhead() : 8;
        List<Slot> created   = new ArrayList<>();

        for (int week = 0; week < weeksAhead; week++) {
            // Monday of the target week
            LocalDate monday = today.plusWeeks(week).with(DayOfWeek.MONDAY);

            for (int day = 0; day < req.getVisitDaysPerWeek() && day < 7; day++) {
                LocalDate slotDate = monday.plusDays(day);
                if (slotDate.isBefore(today)) continue; // skip past dates

                // Generate 20-minute slots from startTime to endTime
                LocalTime current = req.getConsultationStartTime();
                while (current.plusMinutes(20).compareTo(req.getConsultationEndTime()) <= 0) {
                    if (!slotRepository.existsByDoctorIdAndSlotDateAndStartTime(
                            req.getDoctorId(), slotDate, current)) {
                        Slot slot = slotRepository.save(
                                Slot.builder()
                                        .doctorId(req.getDoctorId())
                                        .slotDate(slotDate)
                                        .startTime(current)
                                        .status(SlotStatus.AVAILABLE)
                                        .build()
                        );
                        created.add(slot);
                    }
                    current = current.plusMinutes(20);
                }
            }
        }

        log.info("Generated {} slots for doctorId={}", created.size(), req.getDoctorId());
        return created;
    }

    @Override
    public List<Slot> createSlots(
            Integer doctorId,
            LocalDate date,
            List<LocalTime> startTimes) {

        log.debug("Creating multiple slots: doctorId={}, date={}, times={}",
                doctorId, date, startTimes);

        List<Slot> slotsToSave = startTimes.stream()
                .distinct() // ✅ prevent duplicates in same request
                .filter(time ->
                        !slotRepository.existsByDoctorIdAndSlotDateAndStartTime(
                                doctorId, date, time))
                .map(time -> Slot.builder()
                        .doctorId(doctorId)
                        .slotDate(date)
                        .startTime(time)
                        .status(SlotStatus.AVAILABLE)
                        .build())
                .toList();

        if (slotsToSave.isEmpty()) {
            throw new SlotAlreadyExistsException("All slots already exist");
        }

        return slotRepository.saveAll(slotsToSave);
    }

    @Override
    public List<Slot> getAvailableSlots(Integer doctorId, LocalDate date) {
        log.debug("Fetching available slots for doctorId={}, date={}", doctorId, date);
        return slotRepository.findByDoctorIdAndSlotDateAndStatus(
                doctorId, date, SlotStatus.AVAILABLE);
    }

    @Override
    public Slot blockSlot(Integer slotId) {
        log.info("Blocking slotId={}", slotId);

        Slot slot = find(slotId);
        slot.setStatus(SlotStatus.BLOCKED);
        slot.setHeldByPatientId(null);
        slot.setHoldUntil(null);

        return slotRepository.save(slot);
    }

    @Override
    public Slot holdSlot(Integer slotId, Integer patientId) {
        log.info("Holding slotId={} by patientId={}", slotId, patientId);

        Slot slot = find(slotId);

        // ✅ EXPIRED HOLD CLEANUP
        if (slot.getStatus() == SlotStatus.HELD &&
                slot.getHoldUntil().isBefore(LocalDateTime.now())) {

            log.warn("Expired hold detected for slotId={}, resetting to AVAILABLE", slotId);

            slot.setStatus(SlotStatus.AVAILABLE);
            slot.setHeldByPatientId(null);
            slot.setHoldUntil(null);
        }

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            log.warn("Slot {} is not available. Current status={}",
                    slotId, slot.getStatus());
            throw new InvalidSlotStateException("Slot already in use");
        }

        slot.setStatus(SlotStatus.HELD);
        slot.setHeldByPatientId(patientId);
        slot.setHoldUntil(LocalDateTime.now().plusMinutes(2));

        return slotRepository.save(slot);
    }

    @Override
    public Slot markSlotAsBooked(Integer slotId, Integer patientId) {

        log.info("Booking slotId={} by patientId={}", slotId, patientId);

        Slot slot = find(slotId);

        // Path 1 — direct booking: AVAILABLE → BOOKED (no prior hold step)
        if (slot.getStatus() == SlotStatus.AVAILABLE) {
            slot.setStatus(SlotStatus.BOOKED);
            slot.setHeldByPatientId(patientId);
            slot.setHoldUntil(null);
            log.info("Slot {} booked directly from AVAILABLE by patientId={}", slotId, patientId);
            return slotRepository.save(slot);
        }

        // Path 2 — two-step booking: HELD → BOOKED
        if (slot.getStatus() == SlotStatus.HELD) {

            if (!patientId.equals(slot.getHeldByPatientId())) {
                log.warn("Unauthorized booking attempt: slotId={}, patientId={}", slotId, patientId);
                throw new UnauthorizedSlotAccessException("Slot held by another patient");
            }

            if (slot.getHoldUntil() != null && slot.getHoldUntil().isBefore(LocalDateTime.now())) {
                log.warn("Hold expired for slotId={}", slotId);
                throw new SlotHoldExpiredException("Hold expired");
            }

            slot.setStatus(SlotStatus.BOOKED);
            slot.setHeldByPatientId(null);
            slot.setHoldUntil(null);
            log.info("Slot {} booked from HELD state by patientId={}", slotId, patientId);
            return slotRepository.save(slot);
        }

        // Path 3 — already BOOKED or BLOCKED → reject
        log.warn("Slot {} cannot be booked in state={}", slotId, slot.getStatus());
        throw new InvalidSlotStateException(
                "Slot is not available for booking (status: " + slot.getStatus() + ")");
    }

    private Slot find(Integer slotId) {
        return slotRepository.findById(slotId)
                .orElseThrow(() -> {
                    log.warn("Slot not found: slotId={}", slotId);
                    return new SlotNotFoundException("Slot not found: " + slotId);
                });
    }

    // ===========================
// VERIFY SLOT AVAILABILITY
// ===========================
    @Override
    @Transactional(readOnly = true)
    public SlotStatus getSlotStatus(Integer slotId) {

        log.debug("Getting slot status | slotId={}", slotId);

        Slot slot = find(slotId);

        // ✅ slot time must be in the future
        LocalDateTime slotTime =
                LocalDateTime.of(slot.getSlotDate(), slot.getStartTime());

        if (!slotTime.isAfter(LocalDateTime.now())) {
            log.info(
                    "Slot {} is expired. slotTime={}",
                    slotId, slotTime
            );
            return SlotStatus.EXPIRED;
        }

        // ✅ return actual persisted status
        log.debug(
                "Slot {} status = {}",
                slotId, slot.getStatus()
        );

        return slot.getStatus();
    }

    // ===========================
// CANCEL SLOT (PATIENT)
// ===========================
    @Override
    public Slot cancelSlot(Integer slotId) {

        log.info(
                "Cancel slot requested: slotId={}, patientId={}",
                slotId
        );

        Slot slot = find(slotId);

        // ✅ Only HELD or BOOKED slots can be cancelled
        if (slot.getStatus() != SlotStatus.HELD &&
                slot.getStatus() != SlotStatus.BOOKED) {

            log.warn(
                    "Slot {} cannot be cancelled in state={}",
                    slotId, slot.getStatus()
            );

            throw new InvalidSlotStateException(
                    "Slot cannot be cancelled in state: " + slot.getStatus()
            );
        }

        // ✅ Slot must be in future
        LocalDateTime slotTime =
                LocalDateTime.of(slot.getSlotDate(), slot.getStartTime());

        if (!slotTime.isAfter(LocalDateTime.now())) {
            log.warn(
                    "Slot {} time has already passed. slotTime={}",
                    slotId, slotTime
            );

            throw new InvalidSlotStateException(
                    "Slot time has already passed, cannot cancel"
            );
        }


        // ✅ Reset slot
        slot.setStatus(SlotStatus.AVAILABLE);
        slot.setHeldByPatientId(null);
        slot.setHoldUntil(null);

        log.info("Slot {} cancelled successfully, status reset to AVAILABLE", slotId);

        return slotRepository.save(slot);
    }

    // ===========================
// FETCH ALL AVAILABLE SLOTS
// ===========================
    @Override
    @Transactional(readOnly = true)
    public List<Slot> getAllAvailableSlots() {

        log.debug("Fetching all available slots");

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        List<Slot> slots = slotRepository
                .findByStatus(SlotStatus.AVAILABLE)
                .stream()
                // ✅ Exclude past slots
                .filter(slot ->
                        LocalDateTime.of(
                                slot.getSlotDate(),
                                slot.getStartTime()
                        ).isAfter(now)
                )
                .toList();

        log.info("Total available future slots found={}", slots.size());
        return slots;
    }
    // =========================================
// FETCH AVAILABLE SLOTS BY DOCTOR ID
// =========================================
    @Override
    @Transactional(readOnly = true)
    public List<Slot> getAllAvailableSlotsByDoctor(Integer doctorId) {

        log.debug("Fetching available slots for doctorId={}", doctorId);

        LocalDateTime now = LocalDateTime.now();

        List<Slot> slots = slotRepository
                .findByDoctorIdAndStatus(doctorId, SlotStatus.AVAILABLE)
                .stream()
                // ✅ Only future slots
                .filter(slot ->
                        LocalDateTime.of(
                                slot.getSlotDate(),
                                slot.getStartTime()
                        ).isAfter(now)
                )
                .toList();

        log.info(
                "Available future slots found={} for doctorId={}",
                slots.size(), doctorId
        );

        return slots;
    }

}
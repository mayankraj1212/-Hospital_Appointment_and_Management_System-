package com.cts.hams.dss.service;

import com.cts.hams.dss.exception.SlotAlreadyExistsException;
import com.cts.hams.dss.exception.SlotNotFoundException;
import com.cts.hams.dss.model.Slot;
import com.cts.hams.dss.model.SlotStatus;
import com.cts.hams.dss.repository.SlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SlotServiceImpl unit tests")
class SlotServiceImplTest {

    @Mock
    private SlotRepository slotRepository;

    @InjectMocks
    private SlotServiceImpl slotService;

    private Slot availableSlot;
    private Slot bookedSlot;

    @BeforeEach
    void setUp() {
        availableSlot = Slot.builder()
                .slotId(1)
                .doctorId(10)
                .slotDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(10, 0))
                .status(SlotStatus.AVAILABLE)
                .build();

        bookedSlot = Slot.builder()
                .slotId(2)
                .doctorId(10)
                .slotDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(11, 0))
                .status(SlotStatus.BOOKED)
                .build();
    }

    // ============================
    // CREATE SLOTS
    // ============================

    @Test
    @DisplayName("createSlots — saves new slots when none exist")
    void createSlots_success() {
        when(slotRepository.existsByDoctorIdAndSlotDateAndStartTime(
                eq(10), eq(availableSlot.getSlotDate()), any()))
                .thenReturn(false);

        when(slotRepository.saveAll(any()))
                .thenReturn(List.of(availableSlot));

        List<Slot> result = slotService.createSlots(
                10,
                availableSlot.getSlotDate(),
                List.of(availableSlot.getStartTime())
        );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus())
                .isEqualTo(SlotStatus.AVAILABLE);

        verify(slotRepository).saveAll(any());
    }

    @Test
    @DisplayName("createSlots — throws when all slots already exist")
    void createSlots_throwsWhenDuplicate() {
        when(slotRepository.existsByDoctorIdAndSlotDateAndStartTime(
                eq(10), eq(availableSlot.getSlotDate()), any()))
                .thenReturn(true);

        assertThatThrownBy(() ->
                slotService.createSlots(
                        10,
                        availableSlot.getSlotDate(),
                        List.of(availableSlot.getStartTime())
                ))
                .isInstanceOf(SlotAlreadyExistsException.class);

        verify(slotRepository, never()).saveAll(any());
    }

    // ============================
    // GET SLOT STATUS
    // ============================

    @Test
    @DisplayName("getSlotStatus — returns AVAILABLE for future available slot")
    void getSlotStatus_available() {
        when(slotRepository.findById(1))
                .thenReturn(Optional.of(availableSlot));

        SlotStatus status = slotService.getSlotStatus(1);

        assertThat(status).isEqualTo(SlotStatus.AVAILABLE);
    }

    @Test
    @DisplayName("getSlotStatus — returns BOOKED for future booked slot")
    void getSlotStatus_booked() {
        when(slotRepository.findById(2))
                .thenReturn(Optional.of(bookedSlot));

        SlotStatus status = slotService.getSlotStatus(2);

        assertThat(status).isEqualTo(SlotStatus.BOOKED);
    }

    @Test
    @DisplayName("getSlotStatus — returns EXPIRED for past slot time")
    void getSlotStatus_expired() {
        Slot pastSlot = Slot.builder()
                .slotId(3)
                .slotDate(LocalDate.now().minusDays(1))
                .startTime(LocalTime.of(9, 0))
                .status(SlotStatus.AVAILABLE)
                .build();

        when(slotRepository.findById(3))
                .thenReturn(Optional.of(pastSlot));

        SlotStatus status = slotService.getSlotStatus(3);

        assertThat(status).isEqualTo(SlotStatus.EXPIRED);
    }

    @Test
    @DisplayName("getSlotStatus — throws when slot does not exist")
    void getSlotStatus_notFound() {
        when(slotRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> slotService.getSlotStatus(99))
                .isInstanceOf(SlotNotFoundException.class);
    }
}
package com.cts.hams.dss.schedulers;

import com.cts.hams.dss.repository.SlotRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;


@Component
public class SlotExpiryScheduler {

    @Autowired
    private SlotRepository slotRepository;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void expireOldSlots() {

        LocalDate today = LocalDate.now();
        LocalTime nowTime = LocalTime.now();

        slotRepository.expireSlots(today, nowTime);
    }
}
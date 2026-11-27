package com.ticketbooking.service;

import com.ticketbooking.repository.SeatRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Component
public class SeatLockCleanupService {

    private static final long LOCK_TTL_SECONDS = 180;

    private final SeatRepository seatRepository;

    public SeatLockCleanupService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void releaseExpiredLocks() {
        LocalDateTime expiryTime = LocalDateTime.now().minusSeconds(LOCK_TTL_SECONDS);
        seatRepository.releaseExpiredLocks(expiryTime);
    }
}

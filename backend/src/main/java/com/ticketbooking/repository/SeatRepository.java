package com.ticketbooking.repository;

import com.ticketbooking.entity.Seat;
import com.ticketbooking.enums.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByShowIdOrderBySeatNumberAsc(Long showId);

    List<Seat> findByShowId(Long showId);

    List<Seat> findByShowIdAndStatus(Long showId, SeatStatus status);

    @Query("SELECT s FROM Seat s WHERE s.id IN :seatIds AND s.show.id = :showId")
    List<Seat> findByIdsAndShowId(@Param("seatIds") List<Long> seatIds, @Param("showId") Long showId);

    @Modifying
    @Query("UPDATE Seat s SET s.status = 'AVAILABLE', s.lockedAt = NULL, s.lockedByUser = NULL, s.version = s.version + 1 WHERE s.status = 'LOCKED' AND s.lockedAt < :expiryTime")
    int releaseExpiredLocks(@Param("expiryTime") java.time.LocalDateTime expiryTime);
}
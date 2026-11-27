package com.ticketbooking.service;

import com.ticketbooking.dto.request.BookingConfirmRequestDTO;
import com.ticketbooking.dto.request.SeatLockRequestDTO;
import com.ticketbooking.dto.response.BookingResponseDTO;
import com.ticketbooking.entity.Booking;
import com.ticketbooking.entity.Seat;
import com.ticketbooking.entity.Show;
import com.ticketbooking.enums.BookingStatus;
import com.ticketbooking.enums.SeatStatus;
import com.ticketbooking.repository.BookingRepository;
import com.ticketbooking.repository.SeatRepository;
import com.ticketbooking.repository.ShowRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.username=ticketuser",
    "spring.datasource.password=ticketpass",
    "spring.jpa.hibernate.ddl-auto=update"
})
class BookingIntegrationTest {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingService bookingService;

    private Show show;
    private Long seatId1;
    private Long seatId2;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAllInBatch();
        seatRepository.deleteAllInBatch();
        showRepository.deleteAllInBatch();

        show = new Show("Integration Show", "Integration Venue",
            LocalDateTime.now().plusDays(7), new BigDecimal("100.00"));
        show = showRepository.save(show);

        Seat s1 = new Seat(show, "S1");
        s1.setStatus(SeatStatus.AVAILABLE);
        Seat s2 = new Seat(show, "S2");
        s2.setStatus(SeatStatus.AVAILABLE);
        s1 = seatRepository.save(s1);
        s2 = seatRepository.save(s2);

        seatId1 = s1.getId();
        seatId2 = s2.getId();
    }

    @AfterEach
    void tearDown() {
        try {
            bookingRepository.deleteAllInBatch();
            seatRepository.deleteAllInBatch();
            showRepository.deleteAllInBatch();
        } catch (Exception ignored) {
        }
    }

    @Test
    void persistShowAndSeats() {
        assertThat(show.getId()).isNotNull();
        assertThat(showRepository.count()).isEqualTo(1);
        assertThat(seatRepository.count()).isEqualTo(2);
    }

    @Test
    void uniqueConstraintOnShowAndSeatNumber() {
        Seat duplicate = new Seat(show, "S1");
        assertThatThrownBy(() -> seatRepository.save(duplicate))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void successfulLockAndConfirm() {
        BookingService.SeatLockResponse lock = bookingService.lockSeats(
            new SeatLockRequestDTO(show.getId(), List.of(seatId1, seatId2), "User_A"));

        assertThat(lock.lockedSeatIds()).containsExactly(seatId1, seatId2);

        BookingResponseDTO confirm = bookingService.confirmBooking(
            new BookingConfirmRequestDTO(show.getId(), List.of(seatId1, seatId2), "User_A"));

        assertThat(confirm.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(confirm.getTotalAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(confirm.getBookingReference()).isNotNull();

        List<Seat> seats = seatRepository.findByShowId(show.getId());
        assertThat(seats).allMatch(s -> s.getStatus() == SeatStatus.BOOKED);
        assertThat(seats).allMatch(s -> s.getLockedAt() == null);
        assertThat(seats).allMatch(s -> s.getLockedByUser() == null);
    }

    @Test
    void lockThenSecondUserCannotLockSameSeat() {
        bookingService.lockSeats(
            new SeatLockRequestDTO(show.getId(), List.of(seatId1), "User_A"));

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(show.getId(), List.of(seatId1), "User_B")))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    void wrongUserCannotConfirm() {
        bookingService.lockSeats(
            new SeatLockRequestDTO(show.getId(), List.of(seatId1), "User_A"));

        assertThatThrownBy(() -> bookingService.confirmBooking(
            new BookingConfirmRequestDTO(show.getId(), List.of(seatId1), "User_B")))
            .isInstanceOf(RuntimeException.class);
    }

    @Test
    void optimisticLockVersionIncrementsOnLock() {
        Seat seat = seatRepository.findById(seatId1).orElseThrow();
        Long initialVersion = seat.getVersion();

        bookingService.lockSeats(
            new SeatLockRequestDTO(show.getId(), List.of(seatId1), "User_A"));

        Seat updated = seatRepository.findById(seatId1).orElseThrow();
        assertThat(updated.getVersion()).isGreaterThan(initialVersion);
    }

    @Test
    void mixedSeatTransactionRollback() {
        bookingService.lockSeats(
            new SeatLockRequestDTO(show.getId(), List.of(seatId1), "User_A"));

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(show.getId(), List.of(seatId1, seatId2), "User_B")))
            .isInstanceOf(RuntimeException.class);

        Seat s2 = seatRepository.findById(seatId2).orElseThrow();
        assertThat(s2.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
    }

    @Test
    void concurrentLockSameSeat_oneSuccessOneConflict() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(2);
        AtomicReference<Throwable> errorA = new AtomicReference<>();
        AtomicReference<Throwable> errorB = new AtomicReference<>();
        AtomicReference<Boolean> successA = new AtomicReference<>(false);
        AtomicReference<Boolean> successB = new AtomicReference<>(false);

        Future<?> f1 = executor.submit(() -> {
            try {
                bookingService.lockSeats(
                    new SeatLockRequestDTO(show.getId(), List.of(seatId1), "User_A"));
                successA.set(true);
            } catch (Throwable t) {
                errorA.set(t);
            } finally {
                latch.countDown();
            }
        });

        Future<?> f2 = executor.submit(() -> {
            try {
                bookingService.lockSeats(
                    new SeatLockRequestDTO(show.getId(), List.of(seatId1), "User_B"));
                successB.set(true);
            } catch (Throwable t) {
                errorB.set(t);
            } finally {
                latch.countDown();
            }
        });

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        int successes = (successA.get() != null && successA.get() ? 1 : 0)
            + (successB.get() != null && successB.get() ? 1 : 0);
        assertThat(successes).isEqualTo(1);

        Seat s = seatRepository.findById(seatId1).orElseThrow();
        assertThat(s.getStatus()).isEqualTo(SeatStatus.LOCKED);
    }
}

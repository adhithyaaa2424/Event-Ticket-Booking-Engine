package com.ticketbooking.service;

import com.ticketbooking.dto.request.BookingConfirmRequestDTO;
import com.ticketbooking.dto.request.SeatLockRequestDTO;
import com.ticketbooking.dto.response.BookingResponseDTO;
import com.ticketbooking.dto.response.SeatResponseDTO;
import com.ticketbooking.entity.Booking;
import com.ticketbooking.entity.Seat;
import com.ticketbooking.entity.Show;
import com.ticketbooking.enums.BookingStatus;
import com.ticketbooking.enums.SeatStatus;
import com.ticketbooking.exception.ResourceNotFoundException;
import com.ticketbooking.exception.SeatUnavailableException;
import com.ticketbooking.repository.BookingRepository;
import com.ticketbooking.repository.SeatRepository;
import com.ticketbooking.repository.ShowRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BookingServiceTest {

    private static final Long SHOW_ID = 1L;
    private static final String USER_NAME = "User_482";
    private static final ZoneId ZONE = ZoneId.systemDefault();

    @Mock
    private ShowRepository showRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private Clock clock;

    @InjectMocks
    private BookingService bookingService;

    private Show show;
    private Instant fixedInstant;
    private LocalDateTime fixedLocalDateTime;

    @BeforeEach
    void setUp() {
        fixedInstant = Instant.parse("2026-11-27T10:00:00Z");
        fixedLocalDateTime = LocalDateTime.ofInstant(fixedInstant, ZONE);
        when(clock.instant()).thenReturn(fixedInstant);
        when(clock.getZone()).thenReturn(ZONE);

        show = new Show("Test Show", "Test Venue", fixedLocalDateTime, new BigDecimal("100.00"));
        show.setId(SHOW_ID);
    }

    private Seat seat(Long id, String number, SeatStatus status, String lockedBy, LocalDateTime lockedAt) {
        Seat s = new Seat(show, number);
        s.setId(id);
        s.setStatus(status);
        s.setLockedByUser(lockedBy);
        s.setLockedAt(lockedAt);
        return s;
    }

    @Test
    void lockSeats_success() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L, 2L), SHOW_ID))
            .thenReturn(List.of(seat(1L, "A1", SeatStatus.AVAILABLE, null, null),
                                seat(2L, "A2", SeatStatus.AVAILABLE, null, null)));

        BookingService.SeatLockResponse response = bookingService.lockSeats(
            new SeatLockRequestDTO(SHOW_ID, List.of(1L, 2L), USER_NAME));

        assertThat(response.lockedSeatIds()).containsExactly(1L, 2L);
        assertThat(response.seatNumbers()).containsExactly("A1", "A2");
        assertThat(response.lockExpiresAt()).isEqualTo(fixedLocalDateTime.plusSeconds(180));
    }

    @Test
    void lockSeats_emptySeatIds_rejected() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(SHOW_ID, List.of(), USER_NAME)))
            .isInstanceOf(SeatUnavailableException.class)
            .hasMessage("Seat IDs must not be empty");
    }

    @Test
    void lockSeats_duplicateSeatIds_rejected() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(SHOW_ID, List.of(1L, 1L), USER_NAME)))
            .isInstanceOf(SeatUnavailableException.class)
            .hasMessage("Duplicate seat IDs are not allowed");
    }

    @Test
    void lockSeats_missingShow_rejected() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(SHOW_ID, List.of(1L), USER_NAME)))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void lockSeats_wrongShow_rejected() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L), SHOW_ID)).thenReturn(List.of());

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(SHOW_ID, List.of(1L), USER_NAME)))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void lockSeats_alreadyLocked_rejected() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L), SHOW_ID))
            .thenReturn(List.of(seat(1L, "A1", SeatStatus.LOCKED, "other", fixedLocalDateTime)));

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(SHOW_ID, List.of(1L), USER_NAME)))
            .isInstanceOf(SeatUnavailableException.class)
            .hasMessageContaining("is not available");
    }

    @Test
    void lockSeats_alreadyBooked_rejected() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L), SHOW_ID))
            .thenReturn(List.of(seat(1L, "A1", SeatStatus.BOOKED, null, null)));

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(SHOW_ID, List.of(1L), USER_NAME)))
            .isInstanceOf(SeatUnavailableException.class)
            .hasMessageContaining("is not available");
    }

    @Test
    void lockSeats_mixedAvailability_rollsBack() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L, 2L), SHOW_ID))
            .thenReturn(List.of(seat(1L, "A1", SeatStatus.AVAILABLE, null, null),
                                seat(2L, "A2", SeatStatus.LOCKED, "other", fixedLocalDateTime)));

        assertThatThrownBy(() -> bookingService.lockSeats(
            new SeatLockRequestDTO(SHOW_ID, List.of(1L, 2L), USER_NAME)))
            .isInstanceOf(SeatUnavailableException.class);

        verify(seatRepository, never()).saveAll(anyList());
    }

    @Test
    void confirmBooking_success() {
        List<Seat> lockedSeats = List.of(
            seat(1L, "A1", SeatStatus.LOCKED, USER_NAME, fixedLocalDateTime.minusSeconds(10)),
            seat(2L, "A2", SeatStatus.LOCKED, USER_NAME, fixedLocalDateTime.minusSeconds(10)));
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L, 2L), SHOW_ID)).thenReturn(lockedSeats);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(100L);
            return b;
        });

        BookingResponseDTO response = bookingService.confirmBooking(
            new BookingConfirmRequestDTO(SHOW_ID, List.of(1L, 2L), USER_NAME));

        assertThat(response.getBookingReference()).isNotNull();
        assertThat(response.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(response.getTotalAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(response.getSeatNumbers()).containsExactly("A1", "A2");
    }

    @Test
    void confirmBooking_wrongUser_rejected() {
        List<Seat> lockedSeats = List.of(
            seat(1L, "A1", SeatStatus.LOCKED, "other_user", fixedLocalDateTime.minusSeconds(10)));
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L), SHOW_ID)).thenReturn(lockedSeats);

        assertThatThrownBy(() -> bookingService.confirmBooking(
            new BookingConfirmRequestDTO(SHOW_ID, List.of(1L), USER_NAME)))
            .isInstanceOf(SeatUnavailableException.class)
            .hasMessageContaining("locked by another user");
    }

    @Test
    void confirmBooking_expiredLock_rejected() {
        LocalDateTime lockedLongAgo = fixedLocalDateTime.minusSeconds(200);
        List<Seat> lockedSeats = List.of(
            seat(1L, "A1", SeatStatus.LOCKED, USER_NAME, lockedLongAgo));
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L), SHOW_ID)).thenReturn(lockedSeats);

        assertThatThrownBy(() -> bookingService.confirmBooking(
            new BookingConfirmRequestDTO(SHOW_ID, List.of(1L), USER_NAME)))
            .isInstanceOf(SeatUnavailableException.class)
            .hasMessageContaining("has expired");
    }

    @Test
    void confirmBooking_notLocked_rejected() {
        List<Seat> availableSeats = List.of(
            seat(1L, "A1", SeatStatus.AVAILABLE, null, null));
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L), SHOW_ID)).thenReturn(availableSeats);

        assertThatThrownBy(() -> bookingService.confirmBooking(
            new BookingConfirmRequestDTO(SHOW_ID, List.of(1L), USER_NAME)))
            .isInstanceOf(SeatUnavailableException.class)
            .hasMessageContaining("is not locked");
    }

    @Test
    void confirmBooking_missingShow_rejected() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.confirmBooking(
            new BookingConfirmRequestDTO(SHOW_ID, List.of(1L), USER_NAME)))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void confirmBooking_calculatesCorrectTotal() {
        List<Seat> lockedSeats = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            lockedSeats.add(seat((long) i, "A" + i, SeatStatus.LOCKED, USER_NAME, fixedLocalDateTime.minusSeconds(5)));
        }
        show.setTicketPrice(new BigDecimal("250.50"));
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L, 2L, 3L), SHOW_ID)).thenReturn(lockedSeats);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponseDTO response = bookingService.confirmBooking(
            new BookingConfirmRequestDTO(SHOW_ID, List.of(1L, 2L, 3L), USER_NAME));

        assertThat(response.getTotalAmount()).isEqualByComparingTo(new BigDecimal("751.50"));
    }

    @Test
    void confirmBooking_generatesUniqueUuid() {
        List<Seat> lockedSeats1 = List.of(
            seat(1L, "A1", SeatStatus.LOCKED, USER_NAME, fixedLocalDateTime.minusSeconds(5)));
        List<Seat> lockedSeats2 = List.of(
            seat(2L, "A2", SeatStatus.LOCKED, USER_NAME, fixedLocalDateTime.minusSeconds(5)));
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByIdsAndShowId(List.of(1L), SHOW_ID)).thenReturn(lockedSeats1);
        when(seatRepository.findByIdsAndShowId(List.of(2L), SHOW_ID)).thenReturn(lockedSeats2);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponseDTO r1 = bookingService.confirmBooking(
            new BookingConfirmRequestDTO(SHOW_ID, List.of(1L), USER_NAME));
        BookingResponseDTO r2 = bookingService.confirmBooking(
            new BookingConfirmRequestDTO(SHOW_ID, List.of(2L), USER_NAME));

        assertThat(r1.getBookingReference()).isNotEqualTo(r2.getBookingReference());
        assertThat(UUID.fromString(r1.getBookingReference())).isNotNull();
        assertThat(UUID.fromString(r2.getBookingReference())).isNotNull();
    }

    @Test
    void getSeatsForShow_marksOwnLockedSeats() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.of(show));
        when(seatRepository.findByShowIdOrderBySeatNumberAsc(SHOW_ID))
            .thenReturn(List.of(seat(1L, "A1", SeatStatus.LOCKED, USER_NAME, fixedLocalDateTime),
                                seat(2L, "A2", SeatStatus.LOCKED, "other", fixedLocalDateTime),
                                seat(3L, "A3", SeatStatus.AVAILABLE, null, null)));

        List<SeatResponseDTO> seats = bookingService.getSeatsForShow(SHOW_ID, USER_NAME);

        assertThat(seats).hasSize(3);
        assertThat(seats.get(0).isLockedByCurrentUser()).isTrue();
        assertThat(seats.get(1).isLockedByCurrentUser()).isFalse();
        assertThat(seats.get(2).isLockedByCurrentUser()).isFalse();
    }

    @Test
    void getSeatsForShow_missingShow_rejected() {
        when(showRepository.findById(SHOW_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.getSeatsForShow(SHOW_ID, USER_NAME))
            .isInstanceOf(ResourceNotFoundException.class);
    }
}

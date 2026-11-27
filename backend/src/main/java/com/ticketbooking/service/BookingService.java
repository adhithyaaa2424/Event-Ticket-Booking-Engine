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
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private static final long LOCK_TTL_SECONDS = 180;

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final Clock clock;

    public BookingService(ShowRepository showRepository,
                          SeatRepository seatRepository,
                          BookingRepository bookingRepository,
                          Clock clock) {
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.clock = clock;
    }

    public record SeatLockResponse(List<Long> lockedSeatIds,
                                   List<String> seatNumbers,
                                   LocalDateTime lockExpiresAt) {
    }

    @Transactional(readOnly = true)
    public List<SeatResponseDTO> getSeatsForShow(Long showId, String userName) {
        showRepository.findById(showId)
            .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + showId));
        List<Seat> seats = seatRepository.findByShowIdOrderBySeatNumberAsc(showId);
        return seats.stream()
            .map(seat -> new SeatResponseDTO(
                seat.getId(),
                seat.getSeatNumber(),
                seat.getStatus(),
                seat.getStatus() == SeatStatus.LOCKED
                    && seat.getLockedByUser() != null
                    && seat.getLockedByUser().equals(userName)
            ))
            .collect(Collectors.toList());
    }

    @Transactional
    public SeatLockResponse lockSeats(SeatLockRequestDTO request) {
        Long showId = request.getShowId();
        List<Long> seatIds = request.getSeatIds();
        String userName = request.getUserName();

        if (seatIds == null || seatIds.isEmpty()) {
            throw new SeatUnavailableException("Seat IDs must not be empty");
        }
        if (seatIds.size() != seatIds.stream().distinct().count()) {
            throw new SeatUnavailableException("Duplicate seat IDs are not allowed");
        }

        List<Long> sortedSeatIds = new ArrayList<>(seatIds);
        sortedSeatIds.sort(Long::compareTo);

        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + showId));

        List<Seat> seats = new ArrayList<>(seatRepository.findByIdsAndShowId(sortedSeatIds, showId));
        if (seats.size() != sortedSeatIds.size()) {
            throw new ResourceNotFoundException("One or more seats not found for show " + showId);
        }

        seats.sort(Comparator.comparingLong(Seat::getId));

        LocalDateTime now = LocalDateTime.now(clock);
        for (Seat seat : seats) {
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new SeatUnavailableException(
                    "Seat " + seat.getSeatNumber() + " is not available (status: " + seat.getStatus() + ")");
            }
        }

        LocalDateTime lockExpiresAt = now.plusSeconds(LOCK_TTL_SECONDS);
        for (Seat seat : seats) {
            seat.setStatus(SeatStatus.LOCKED);
            seat.setLockedAt(now);
            seat.setLockedByUser(userName);
        }

        return new SeatLockResponse(
            seats.stream().map(Seat::getId).collect(Collectors.toList()),
            seats.stream().map(Seat::getSeatNumber).collect(Collectors.toList()),
            lockExpiresAt
        );
    }

    @Transactional
    public BookingResponseDTO confirmBooking(BookingConfirmRequestDTO request) {
        Long showId = request.getShowId();
        List<Long> seatIds = request.getSeatIds();
        String userName = request.getUserName();

        if (seatIds == null || seatIds.isEmpty()) {
            throw new SeatUnavailableException("Seat IDs must not be empty");
        }

        List<Long> sortedSeatIds = new ArrayList<>(seatIds);
        sortedSeatIds.sort(Long::compareTo);

        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + showId));

        List<Seat> seats = new ArrayList<>(seatRepository.findByIdsAndShowId(sortedSeatIds, showId));
        if (seats.size() != sortedSeatIds.size()) {
            throw new ResourceNotFoundException("One or more seats not found for show " + showId);
        }

        seats.sort(Comparator.comparingLong(Seat::getId));

        LocalDateTime now = LocalDateTime.now(clock);
        List<String> seatNumbers = new ArrayList<>();
        for (Seat seat : seats) {
            if (seat.getStatus() != SeatStatus.LOCKED) {
                throw new SeatUnavailableException(
                    "Seat " + seat.getSeatNumber() + " is not locked (status: " + seat.getStatus() + ")");
            }
            if (!userName.equals(seat.getLockedByUser())) {
                throw new SeatUnavailableException(
                    "Seat " + seat.getSeatNumber() + " is locked by another user");
            }
            if (seat.getLockedAt() == null
                || Duration.between(seat.getLockedAt(), now).getSeconds() > LOCK_TTL_SECONDS) {
                throw new SeatUnavailableException(
                    "Lock for seat " + seat.getSeatNumber() + " has expired");
            }
            seatNumbers.add(seat.getSeatNumber());
            seat.setStatus(SeatStatus.BOOKED);
            seat.setLockedAt(null);
            seat.setLockedByUser(null);
        }

        BigDecimal totalAmount = show.getTicketPrice().multiply(BigDecimal.valueOf(seatNumbers.size()));

        Booking booking = new Booking(userName, showId,
            String.join(",", seatNumbers), totalAmount, BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        return new BookingResponseDTO(
            booking.getBookingReference(),
            booking.getUserName(),
            booking.getShowId(),
            seatNumbers,
            booking.getTotalAmount(),
            booking.getStatus(),
            booking.getCreatedAt()
        );
    }
}

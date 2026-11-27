package com.ticketbooking.controller;

import com.ticketbooking.dto.request.BookingConfirmRequestDTO;
import com.ticketbooking.dto.request.SeatLockRequestDTO;
import com.ticketbooking.dto.response.BookingResponseDTO;
import com.ticketbooking.dto.response.SeatResponseDTO;
import com.ticketbooking.service.BookingService;
import com.ticketbooking.service.BookingService.SeatLockResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/shows/{showId}/seats")
    public ResponseEntity<List<SeatResponseDTO>> getSeatsForShow(
            @PathVariable Long showId,
            @RequestParam(required = false) String userName) {
        List<SeatResponseDTO> seats = bookingService.getSeatsForShow(showId, userName);
        return ResponseEntity.ok(seats);
    }

    @PostMapping("/lock")
    public ResponseEntity<SeatLockResponse> lockSeats(@Valid @RequestBody SeatLockRequestDTO request) {
        SeatLockResponse response = bookingService.lockSeats(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm")
    public ResponseEntity<BookingResponseDTO> confirmBooking(@Valid @RequestBody BookingConfirmRequestDTO request) {
        BookingResponseDTO response = bookingService.confirmBooking(request);
        return ResponseEntity.ok(response);
    }
}
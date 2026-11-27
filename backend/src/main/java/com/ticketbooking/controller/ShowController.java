package com.ticketbooking.controller;

import com.ticketbooking.dto.response.ShowResponseDTO;
import com.ticketbooking.dto.response.SeatResponseDTO;
import com.ticketbooking.service.BookingService;
import com.ticketbooking.service.ShowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;
    private final BookingService bookingService;

    public ShowController(ShowService showService,
                          BookingService bookingService) {
        this.showService = showService;
        this.bookingService = bookingService;
    }

    @GetMapping
    public ResponseEntity<List<ShowResponseDTO>> getAllShows() {
        List<ShowResponseDTO> shows = showService.getAllShows();
        return ResponseEntity.ok(shows);
    }

    @GetMapping("/{showId}")
    public ResponseEntity<ShowResponseDTO> getShowById(@PathVariable Long showId) {
        ShowResponseDTO show = showService.getShowById(showId);
        return ResponseEntity.ok(show);
    }

    @GetMapping("/{showId}/seats")
    public ResponseEntity<List<SeatResponseDTO>> getSeatsForShow(
            @PathVariable Long showId,
            @RequestParam(required = false) String userName) {
        List<SeatResponseDTO> seats = bookingService.getSeatsForShow(showId, userName);
        return ResponseEntity.ok(seats);
    }
}
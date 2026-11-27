package com.ticketbooking.seeder;

import com.ticketbooking.entity.Booking;
import com.ticketbooking.entity.Seat;
import com.ticketbooking.entity.Show;
import com.ticketbooking.enums.SeatStatus;
import com.ticketbooking.repository.BookingRepository;
import com.ticketbooking.repository.SeatRepository;
import com.ticketbooking.repository.ShowRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    private static final String[] ROWS = {"A", "B", "C", "D", "E"};
    private static final int SEATS_PER_ROW = 8;

    public DataSeeder(ShowRepository showRepository, SeatRepository seatRepository, BookingRepository bookingRepository) {
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (showRepository.count() > 0) {
            return;
        }

        Show show1 = new Show(
            "Interstellar: IMAX Re-Release",
            "Chennai IMAX Theatre",
            LocalDateTime.now().plusDays(7).with(LocalTime.of(19, 30)),
            new BigDecimal("450.00")
        );
        Show show2 = new Show(
            "Dune: Part Two",
            "PVR Grand Mall",
            LocalDateTime.now().plusDays(7).with(LocalTime.of(21, 0)),
            new BigDecimal("350.00")
        );

        show1 = showRepository.save(show1);
        show2 = showRepository.save(show2);

        List<Seat> seats = new ArrayList<>();
        for (Show show : List.of(show1, show2)) {
            for (String row : ROWS) {
                for (int i = 1; i <= SEATS_PER_ROW; i++) {
                    seats.add(new Seat(show, row + i));
                }
            }
        }
        seatRepository.saveAll(seats);
    }
}
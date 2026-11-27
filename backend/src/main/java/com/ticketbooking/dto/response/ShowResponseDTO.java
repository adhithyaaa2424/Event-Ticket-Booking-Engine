package com.ticketbooking.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ShowResponseDTO {

    private Long id;
    private String title;
    private String venue;
    private LocalDateTime showTime;
    private BigDecimal ticketPrice;

    public ShowResponseDTO() {
    }

    public ShowResponseDTO(Long id, String title, String venue, LocalDateTime showTime, BigDecimal ticketPrice) {
        this.id = id;
        this.title = title;
        this.venue = venue;
        this.showTime = showTime;
        this.ticketPrice = ticketPrice;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public LocalDateTime getShowTime() {
        return showTime;
    }

    public void setShowTime(LocalDateTime showTime) {
        this.showTime = showTime;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(BigDecimal ticketPrice) {
        this.ticketPrice = ticketPrice;
    }
}
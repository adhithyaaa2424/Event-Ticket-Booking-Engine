package com.ticketbooking.dto.response;

import com.ticketbooking.enums.SeatStatus;

public class SeatResponseDTO {

    private Long id;
    private String seatNumber;
    private SeatStatus status;
    private boolean lockedByCurrentUser;

    public SeatResponseDTO() {
    }

    public SeatResponseDTO(Long id, String seatNumber, SeatStatus status, boolean lockedByCurrentUser) {
        this.id = id;
        this.seatNumber = seatNumber;
        this.status = status;
        this.lockedByCurrentUser = lockedByCurrentUser;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public boolean isLockedByCurrentUser() {
        return lockedByCurrentUser;
    }

    public void setLockedByCurrentUser(boolean lockedByCurrentUser) {
        this.lockedByCurrentUser = lockedByCurrentUser;
    }
}
package com.ticketbooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class BookingConfirmRequestDTO {

    @NotNull(message = "showId is required")
    private Long showId;

    @NotEmpty(message = "seatIds must not be empty")
    @Size(max = 8, message = "Maximum 8 seats can be confirmed at once")
    private List<Long> seatIds;

    @NotBlank(message = "userName is required")
    private String userName;

    public BookingConfirmRequestDTO() {
    }

    public BookingConfirmRequestDTO(Long showId, List<Long> seatIds, String userName) {
        this.showId = showId;
        this.seatIds = seatIds;
        this.userName = userName;
    }

    public Long getShowId() {
        return showId;
    }

    public void setShowId(Long showId) {
        this.showId = showId;
    }

    public List<Long> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<Long> seatIds) {
        this.seatIds = seatIds;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
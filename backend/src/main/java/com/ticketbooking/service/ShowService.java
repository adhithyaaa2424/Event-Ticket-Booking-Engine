package com.ticketbooking.service;

import com.ticketbooking.dto.response.ShowResponseDTO;
import com.ticketbooking.entity.Show;
import com.ticketbooking.exception.ResourceNotFoundException;
import com.ticketbooking.repository.ShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ShowService {

    private final ShowRepository showRepository;

    public ShowService(ShowRepository showRepository) {
        this.showRepository = showRepository;
    }

    public List<ShowResponseDTO> getAllShows() {
        return showRepository.findAll().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    public ShowResponseDTO getShowById(Long showId) {
        Show show = showRepository.findById(showId)
            .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + showId));
        return mapToDTO(show);
    }

    public Show getShowEntity(Long showId) {
        return showRepository.findById(showId)
            .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + showId));
    }

    private ShowResponseDTO mapToDTO(Show show) {
        return new ShowResponseDTO(
            show.getId(),
            show.getTitle(),
            show.getVenue(),
            show.getShowTime(),
            show.getTicketPrice()
        );
    }
}
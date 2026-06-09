package PresentationLayer.DTOs;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ReservationRequestDTO {
    private UUID idBook;
    private LocalDateTime reservationDate;
}
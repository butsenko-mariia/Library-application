package PresentationLayer.DTOs;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ReservationResponseDTO {
    private UUID idReservation;
    private UUID idBookCopy;
    private String bookTitle;
    private UUID idReader;
    private String readerFullName;
    private LocalDateTime reservationDate;
    private String status;
}
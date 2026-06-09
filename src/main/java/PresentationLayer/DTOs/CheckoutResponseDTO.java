package PresentationLayer.DTOs;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CheckoutResponseDTO {
    private UUID idCheckout;
    private String bookTitle;
    private UUID bookCopyId;
    private LocalDateTime issueDate;
    private LocalDate expectedReturnDate;
    private String status;
    private Boolean isCancelled;
    private String cancelReason;
    private String adminCancelledName;
}
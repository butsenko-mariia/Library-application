package PresentationLayer.DTOs;

import lombok.Data;
import java.util.UUID;

@Data
public class CheckoutRequestDTO {
    private UUID idBookCopy;
    private UUID idReader;
    private UUID idEmployeeIssued;
    private int loanDays; // На скільки днів видається книга (зазвичай 14 або 30)
}
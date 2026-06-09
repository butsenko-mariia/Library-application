package PresentationLayer.DTOs;

import PersistenceLayer.Models.BookCopy;
import lombok.Data;
import java.util.UUID;

@Data
public class BookCopyDTO {
    private UUID idCopy;
    private String inventoryNumber;
    private String status;
    private String condition;
}
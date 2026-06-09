package PresentationLayer.DTOs;

import lombok.Data;
import java.util.UUID;

@Data
public class ReturnRequestDTO {
    private UUID idEmployeeReceived; // Хто з працівників приймає книгу назад
}
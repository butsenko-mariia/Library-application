package PresentationLayer.DTOs;

import PersistenceLayer.Enums.InventoryOperationType;
import lombok.Data;
import java.util.UUID;

@Data
public class InventoryLogRequestDTO {
    private UUID idCopy;
    private UUID idEmployee;
    private InventoryOperationType operationType;
    private String comment;
}
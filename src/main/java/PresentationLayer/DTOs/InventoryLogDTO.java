package PresentationLayer.DTOs;

import PersistenceLayer.Enums.InventoryOperationType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;
@Data
public class InventoryLogDTO {
    private UUID idInventoryLog;
    private String inventoryNumber;
    private EmployeeDTO employee;
    private InventoryOperationType operationType;
    private LocalDateTime operationDate;
    private String comment;
    private Boolean isCancelled;
    private String cancelReason;
}

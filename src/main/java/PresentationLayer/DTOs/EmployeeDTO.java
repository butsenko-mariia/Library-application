package PresentationLayer.DTOs;

import PersistenceLayer.Enums.EmployeeRole;
import lombok.Data;

import java.util.UUID;
@Data
public class EmployeeDTO {
    private UUID idEmployee;
    private String fullName;
    private String emailLogin;
    private EmployeeRole role;
    private String status;
}

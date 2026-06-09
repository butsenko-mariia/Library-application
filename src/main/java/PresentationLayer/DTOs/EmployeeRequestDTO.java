package PresentationLayer.DTOs;

import PersistenceLayer.Enums.EmployeeRole;
import lombok.Data;

import java.util.UUID;
@Data
public class EmployeeRequestDTO {
    private UUID idEmployee;
    private String fullName;
    private String emailLogin;
    private String password;
    private EmployeeRole role;
    private String status;
}

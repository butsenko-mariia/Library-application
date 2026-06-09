package PresentationLayer.DTOs;

import PersistenceLayer.Enums.UserStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class UserResponseDTO {
    private UUID idReader;
    private String fullName;
    private String emailLogin;
    private String status;

    private LocalDate birthDate;
    private String address;
    private String phone;
    private String workStudyPlace;
    private LocalDateTime createdAt;
}
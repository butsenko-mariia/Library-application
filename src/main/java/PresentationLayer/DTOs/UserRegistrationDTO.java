package PresentationLayer.DTOs;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserRegistrationDTO {
    private String fullName;
    private String emailLogin;
    private String password;
    private LocalDate birthDate;
    private String phone;
    private String workStudyPlace;
    private String address;
}
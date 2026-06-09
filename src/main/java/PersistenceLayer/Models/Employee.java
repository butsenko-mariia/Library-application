package PersistenceLayer.Models;

import PersistenceLayer.Enums.EmployeeRole;
import PersistenceLayer.Enums.EmployeeStatus;
import PersistenceLayer.Enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "employees")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id_employee", updatable = false, nullable = false)
    private UUID idEmployee;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email_login", nullable = false, unique = true, length = 150)
    private String emailLogin;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private EmployeeRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EmployeeStatus status;
}
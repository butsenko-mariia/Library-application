package BusinessLayer.Security;

import PersistenceLayer.Enums.EmployeeRole;
import PersistenceLayer.Enums.EmployeeStatus;
import PersistenceLayer.Models.Employee;
import PersistenceLayer.Repositories.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Перевіряємо, чи є вже такий користувач, щоб не створювати дублікатів при кожному запуску
        if (employeeRepo.findByEmailLogin("admin@lib.com").isEmpty()) {

            Employee admin = Employee.builder()
                    .fullName("Головний Адміністратор")
                    .emailLogin("admin@lib.com")
                    .passwordHash(passwordEncoder.encode("admin123")) // Тут Spring сам правильно захешує пароль
                    .role(EmployeeRole.ADMIN)
                    .status(EmployeeStatus.ACTIVE)
                    .build();

            employeeRepo.save(admin);
            System.out.println("✅ Дефолтного адміністратора створено!");
            System.out.println("👉 Логін: admin@lib.com");
            System.out.println("👉 Пароль: admin123");
        }
    }
}
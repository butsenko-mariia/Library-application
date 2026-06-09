package BusinessLayer.Security;

import PersistenceLayer.Models.Employee;
import PersistenceLayer.Models.User;
import PersistenceLayer.Repositories.EmployeeRepository;
import PersistenceLayer.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepo;
    private final UserRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<Employee> employee = employeeRepo.findByEmailLogin(email);
        if (employee.isPresent()) {
            return new CustomUserDetails(
                    employee.get().getIdEmployee(),
                    employee.get().getEmailLogin(),
                    employee.get().getPasswordHash(),
                    "ROLE_" + employee.get().getRole().name()
            );
        }

        Optional<User> user = userRepo.findByEmailLogin(email);
        if (user.isPresent()) {
            return new CustomUserDetails(
                    user.get().getIdReader(),
                    user.get().getEmailLogin(),
                    user.get().getPasswordHash(),
                    "ROLE_READER"
            );
        }

        throw new UsernameNotFoundException("Користувача з email " + email + " не знайдено");
    }
}
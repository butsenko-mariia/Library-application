package BusinessLayer.Services;

import BusinessLayer.Exceptions.InvalidDataException;
import BusinessLayer.Exceptions.ResourceNotFoundException;
import PersistenceLayer.Enums.EmployeeStatus;
import PersistenceLayer.Models.Employee;
import PersistenceLayer.Repositories.EmployeeRepository;
import PresentationLayer.DTOs.EmployeeDTO;
import PresentationLayer.DTOs.EmployeeRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public EmployeeDTO createEmployee(EmployeeRequestDTO request) {
        if (employeeRepo.findByEmailLogin(request.getEmailLogin()).isPresent()) {
            throw new InvalidDataException("Працівник з таким email вже існує!");
        }

        Employee employee = Employee.builder()
                .fullName(request.getFullName())
                .emailLogin(request.getEmailLogin())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(EmployeeStatus.ACTIVE)
                .build();

        Employee savedEmployee = employeeRepo.save(employee);
        return convertToDTO(savedEmployee);
    }

    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepo.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public EmployeeDTO getEmployeeById(UUID id) {
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Працівника не знайдено"));
        return convertToDTO(employee);
    }

    @Transactional
    public EmployeeDTO updateEmployee(UUID id, EmployeeRequestDTO request) {
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Працівника не знайдено"));

        if (!employee.getEmailLogin().equals(request.getEmailLogin()) &&
                employeeRepo.findByEmailLogin(request.getEmailLogin()).isPresent()) {
            throw new InvalidDataException("Цей email вже зайнятий іншим працівником!");
        }

        employee.setFullName(request.getFullName());
        employee.setEmailLogin(request.getEmailLogin());
        employee.setRole(request.getRole());

        if ( request.getPassword() != null && ! request.getPassword().isEmpty()) {
            employee.setPasswordHash(passwordEncoder.encode( request.getPassword()));
        }

        return convertToDTO(employeeRepo.save(employee));
    }

    @Transactional
    public void changeEmployeeStatus(UUID idEmployee, EmployeeStatus newStatus) {
        Employee employee = employeeRepo.findById(idEmployee)
                .orElseThrow(() -> new ResourceNotFoundException("Працівника з ID " + idEmployee + " не знайдено"));
        employee.setStatus(newStatus);
        employeeRepo.save(employee);
    }

    @Transactional
    public void deleteEmployee(UUID id) {
        Employee employee = employeeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Працівника не знайдено"));
        employee.setStatus(EmployeeStatus.FIRED);
        employeeRepo.save(employee);
    }

    private EmployeeDTO convertToDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setIdEmployee(employee.getIdEmployee());
        dto.setFullName(employee.getFullName());
        dto.setEmailLogin(employee.getEmailLogin());
        dto.setRole(employee.getRole());
        dto.setStatus(employee.getStatus().name());
        return dto;
    }
}
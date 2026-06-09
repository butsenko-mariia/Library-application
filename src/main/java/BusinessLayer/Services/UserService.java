package BusinessLayer.Services;

import BusinessLayer.Exceptions.InvalidDataException;
import BusinessLayer.Exceptions.ResourceNotFoundException;
import PersistenceLayer.Enums.UserStatus;
import PersistenceLayer.Models.User;
import PersistenceLayer.Repositories.UserRepository;
import PresentationLayer.DTOs.UserRegistrationDTO;
import PresentationLayer.DTOs.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDTO registerUser(UserRegistrationDTO dto) {
        if (userRepo.existsByEmailLogin(dto.getEmailLogin())) {
            throw new InvalidDataException("Користувач з email " + dto.getEmailLogin() + " вже зареєстрований!");
        }

        User user = User.builder()
                .fullName(dto.getFullName())
                .emailLogin(dto.getEmailLogin())
                .birthDate(dto.getBirthDate())
                .address(dto.getAddress())
                .phone(dto.getPhone())
                .workStudyPlace(dto.getWorkStudyPlace())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepo.save(user);
        return convertToResponseDTO(savedUser);
    }

    public List<UserResponseDTO> getAllReaders() {
        return userRepo.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    public UserResponseDTO getReaderResponseById(UUID id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Читача з ID " + id + " не знайдено"));
        return convertToResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO update(UUID id, UserRegistrationDTO details) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Читача не знайдено"));

        if (!user.getEmailLogin().equals(details.getEmailLogin()) &&
                userRepo.existsByEmailLogin(details.getEmailLogin())) {
            throw new InvalidDataException("Цей email вже зайнятий іншим користувачем!");
        }

        user.setFullName(details.getFullName());
        user.setBirthDate(details.getBirthDate());
        user.setAddress(details.getAddress());
        user.setPhone(details.getPhone());
        user.setWorkStudyPlace(details.getWorkStudyPlace());
        user.setEmailLogin(details.getEmailLogin());

        if (details.getPassword() != null && !details.getPassword().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(details.getPassword()));
        }

        return convertToResponseDTO(userRepo.save(user));
    }

    @Transactional
    public void changeUserStatus(UUID idReader, UserStatus newStatus) {
        User user = userRepo.findById(idReader)
                .orElseThrow(() -> new ResourceNotFoundException("Читача з ID " + idReader + " не знайдено"));
        user.setStatus(newStatus);
        userRepo.save(user);
    }

    @Transactional
    public void delete(UUID id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Читача не знайдено"));
        user.setStatus(UserStatus.INACTIVE);
        userRepo.save(user);
    }

    private UserResponseDTO convertToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setIdReader(user.getIdReader());
        dto.setFullName(user.getFullName());
        dto.setEmailLogin(user.getEmailLogin());
        dto.setStatus(user.getStatus().name());
        dto.setBirthDate(user.getBirthDate());
        dto.setAddress(user.getAddress());
        dto.setPhone(user.getPhone());
        dto.setWorkStudyPlace(user.getWorkStudyPlace());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
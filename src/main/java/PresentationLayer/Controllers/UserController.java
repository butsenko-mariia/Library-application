package PresentationLayer.Controllers;

import BusinessLayer.Services.UserService;
import PersistenceLayer.Enums.UserStatus;
import PresentationLayer.DTOs.UserRegistrationDTO;
import PresentationLayer.DTOs.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<UserResponseDTO> registerUser(@RequestBody UserRegistrationDTO dto) {
        UserResponseDTO createdUser = userService.registerUser(dto);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<List<UserResponseDTO>> getAllReaders() {
        List<UserResponseDTO> readers = userService.getAllReaders();
        return ResponseEntity.ok(readers);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN') or (hasRole('READER') and #id == authentication.principal.id)")
    public ResponseEntity<UserResponseDTO> getReaderById(@PathVariable UUID id) {
        UserResponseDTO user = userService.getReaderResponseById(id);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable UUID id, @RequestBody UserRegistrationDTO details) {
        UserResponseDTO updatedUser = userService.update(id, details);
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> changeUserStatus(@PathVariable UUID id, @RequestParam UserStatus newStatus) {
        userService.changeUserStatus(id, newStatus);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
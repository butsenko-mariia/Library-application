package PresentationLayer.Controllers;

import BusinessLayer.Security.CustomUserDetails;
import BusinessLayer.Services.ReservationService;
import PresentationLayer.DTOs.ReservationRequestDTO;
import PresentationLayer.DTOs.ReservationResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('READER', 'LIBRARIAN', 'ADMIN')")
    public ResponseEntity<ReservationResponseDTO> createReservation(
            @RequestBody ReservationRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails reader) {

        ReservationResponseDTO response = reservationService.createReservation(request, reader.getId());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<List<ReservationResponseDTO>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @GetMapping("/reader/{readerId}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN') or (hasRole('READER') and #readerId == authentication.principal.id)")
    public ResponseEntity<List<ReservationResponseDTO>> getReservationsByReader(@PathVariable UUID readerId) {
        return ResponseEntity.ok(reservationService.getReservationsByReader(readerId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('READER', 'LIBRARIAN', 'ADMIN')")
    public ResponseEntity<Void> cancelReservation(@PathVariable UUID id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }
}
package PresentationLayer.Controllers;

import BusinessLayer.Security.CustomUserDetails;
import BusinessLayer.Services.CheckoutService;
import PresentationLayer.DTOs.CancelCheckoutRequestDTO;
import PresentationLayer.DTOs.CheckoutRequestDTO;
import PresentationLayer.DTOs.CheckoutResponseDTO;
import PresentationLayer.DTOs.ReturnRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/checkouts")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping("/issue")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<CheckoutResponseDTO> issueBook(@RequestBody CheckoutRequestDTO request) {
        CheckoutResponseDTO response = checkoutService.issueBook(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<CheckoutResponseDTO> returnBook(
            @PathVariable UUID id,
            @RequestBody ReturnRequestDTO request) {
        return ResponseEntity.ok(checkoutService.returnBook(id, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<List<CheckoutResponseDTO>> getAllCheckouts() {
        return ResponseEntity.ok(checkoutService.getAllCheckouts());
    }

    @GetMapping("/reader/{readerId}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN') or (hasRole('READER') and #readerId == authentication.principal.id)")
    public ResponseEntity<List<CheckoutResponseDTO>> getReaderCheckouts(@PathVariable UUID readerId) {
        return ResponseEntity.ok(checkoutService.getReaderCheckouts(readerId));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CheckoutResponseDTO> cancelCheckout(
            @PathVariable UUID id,
            @RequestBody CancelCheckoutRequestDTO cancelRequest,
            @AuthenticationPrincipal CustomUserDetails admin) {

        CheckoutResponseDTO response = checkoutService.cancelCheckout(id, admin.getId(), cancelRequest.getCancelReason());
        return ResponseEntity.ok(response);
    }
}
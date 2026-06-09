package PresentationLayer.Controllers;

import BusinessLayer.Security.CustomUserDetails;
import BusinessLayer.Services.InventoryLogService;
import PresentationLayer.DTOs.CheckoutResponseDTO;
import PresentationLayer.DTOs.InventoryLogDTO;
import PresentationLayer.DTOs.InventoryLogRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory-logs")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class InventoryLogController {

    private final InventoryLogService inventoryLogService;

    @PostMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<InventoryLogDTO> createLog(@RequestBody InventoryLogRequestDTO request) {
        InventoryLogDTO newLog = inventoryLogService.createLog(request);
        return new ResponseEntity<>(newLog, HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<List<InventoryLogDTO>> getAllLogs() {
        return ResponseEntity.ok(inventoryLogService.getAllLogs());
    }

    @GetMapping("/copy/{idCopy}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<List<InventoryLogDTO>> getLogsByCopy(@PathVariable UUID idCopy) {
        return ResponseEntity.ok(inventoryLogService.getLogsByCopy(idCopy));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryLogDTO> cancelLog(
            @PathVariable UUID id,
            @RequestParam String reason,
            @AuthenticationPrincipal CustomUserDetails admin) {

        InventoryLogDTO response = inventoryLogService.cancelLog(id, admin.getId(), reason);
        return ResponseEntity.ok(response);
    }
}
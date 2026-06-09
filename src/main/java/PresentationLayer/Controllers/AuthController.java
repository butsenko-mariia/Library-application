package PresentationLayer.Controllers;

import BusinessLayer.Security.CustomUserDetails;
import BusinessLayer.Security.JwtService;
import PresentationLayer.DTOs.AuthResponseDTO;
import PresentationLayer.DTOs.LoginRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        String jwtToken = jwtService.generateToken(user);

        return ResponseEntity.ok(AuthResponseDTO.builder()
                .token(jwtToken)
                .idUser(user.getId())
                .role(user.getAuthorities().iterator().next().getAuthority())
                .build());
    }
}
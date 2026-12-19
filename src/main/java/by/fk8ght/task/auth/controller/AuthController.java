package by.fk8ght.task.auth.controller;

import by.fk8ght.task.auth.model.dto.CredentialsRequestDTO;
import by.fk8ght.task.auth.model.dto.TokenResponseDTO;
import by.fk8ght.task.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<TokenResponseDTO> register(@Valid @RequestBody CredentialsRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody CredentialsRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }
}

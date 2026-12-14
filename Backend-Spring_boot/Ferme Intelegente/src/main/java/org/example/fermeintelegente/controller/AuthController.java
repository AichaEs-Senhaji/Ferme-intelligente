package org.example.fermeintelegente.controller;

import jakarta.validation.Valid;
import org.example.fermeintelegente.dto.AuthResponse;
import org.example.fermeintelegente.dto.LoginRequest;
import org.example.fermeintelegente.dto.RegisterRequest;
import org.example.fermeintelegente.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(authService.login(request));
    }
}
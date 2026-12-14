package org.example.fermeintelegente.dto;

public record AuthResponse(
        String token,
        String id,
        String nom,
        String email,
        String role
) {}
package org.example.fermeintelegente.service;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import org.example.fermeintelegente.dto.AuthResponse;
import org.example.fermeintelegente.dto.LoginRequest;
import org.example.fermeintelegente.dto.RegisterRequest;
import org.example.fermeintelegente.model.Utilisateur;
import org.example.fermeintelegente.security.JwtService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class AuthService {

    private static final String COL_USERS = "utilisateurs";

    private final Firestore firestore;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(Firestore firestore, JwtService jwtService) {
        this.firestore = firestore;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) throws ExecutionException, InterruptedException {
        String emailNorm = request.email().trim().toLowerCase();
        List<QueryDocumentSnapshot> existing = firestore.collection(COL_USERS)
                .whereEqualTo("email", emailNorm)
                .get().get().getDocuments();

        if (!existing.isEmpty()) {
            throw new IllegalArgumentException("Un compte existe déjà avec cet email.");
        }

        var docRef = firestore.collection(COL_USERS).document();
        Utilisateur user = new Utilisateur(
                docRef.getId(),
                request.nom().trim(),
                emailNorm,
                passwordEncoder.encode(request.password()),
                "USER"
        );
        docRef.set(user).get();

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getId(), user.getNom(), user.getEmail(), user.getRole());
    }

    public AuthResponse login(LoginRequest request) throws ExecutionException, InterruptedException {
        String emailNorm = request.email().trim().toLowerCase();
        List<QueryDocumentSnapshot> docs = firestore.collection(COL_USERS)
                .whereEqualTo("email", emailNorm)
                .get().get().getDocuments();

        if (docs.isEmpty()) {
            throw new IllegalArgumentException("Email ou mot de passe incorrect.");
        }

        Utilisateur user = docs.get(0).toObject(Utilisateur.class);
        if (user == null || user.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Email ou mot de passe incorrect.");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getId(), user.getNom(), user.getEmail(), user.getRole());
    }
}
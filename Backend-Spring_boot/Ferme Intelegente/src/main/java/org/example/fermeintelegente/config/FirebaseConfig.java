package org.example.fermeintelegente.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class FirebaseConfig {

    @Value("${firebase.credentials.path:classpath:serviceAccountKey.json}")
    private String credentialsPath;

    @Bean
    public FirebaseApp firebaseApp() throws IOException {
        if (!FirebaseApp.getApps().isEmpty()) {
            return FirebaseApp.getInstance();
        }

        try (InputStream serviceAccount = openCredentialsStream(credentialsPath)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            return FirebaseApp.initializeApp(options);
        }
    }

    @Bean
    public Firestore firestore(FirebaseApp firebaseApp) {
        return FirestoreClient.getFirestore(firebaseApp);
    }

    private InputStream openCredentialsStream(String rawPath) throws IOException {
        String cleaned = rawPath == null ? "" : rawPath.trim();
        if (cleaned.startsWith("classpath:")) {
            String resourceName = cleaned.substring("classpath:".length()).replaceFirst("^/+", "");
            return new ClassPathResource(resourceName).getInputStream();
        }

        String normalizedFilePath = cleaned.startsWith("file:")
                ? cleaned.substring("file:".length()).replaceFirst("^/+", "")
                : cleaned;
        Path path = Path.of(normalizedFilePath);
        if (!Files.exists(path)) {
            throw new IOException("Fichier de clé Firebase introuvable : " + path.toAbsolutePath());
        }
        return Files.newInputStream(path);
    }
}
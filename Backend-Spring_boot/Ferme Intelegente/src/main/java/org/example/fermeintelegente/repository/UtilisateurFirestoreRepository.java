package org.example.fermeintelegente.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import org.example.fermeintelegente.model.Utilisateur;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Repository
public class UtilisateurFirestoreRepository {

    private static final String COLLECTION = "users";
    private final Firestore firestore;

    public UtilisateurFirestoreRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public Optional<Utilisateur> findByEmail(String email) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION)
                .whereEqualTo("email", email.toLowerCase().trim())
                .limit(1)
                .get();

        List<QueryDocumentSnapshot> docs = future.get().getDocuments();
        if (docs.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(mapDoc(docs.get(0)));
    }

    public Utilisateur save(Utilisateur user) throws ExecutionException, InterruptedException {
        DocumentReference docRef = (user.getId() != null && !user.getId().isBlank())
                ? firestore.collection(COLLECTION).document(user.getId())
                : firestore.collection(COLLECTION).document();

        String id = docRef.getId();
        user.setId(id);

        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("nom", user.getNom());
        data.put("email", user.getEmail().toLowerCase().trim());
        data.put("passwordHash", user.getPasswordHash());
        data.put("createdAt", user.getCreatedAt());

        docRef.set(data).get();
        return user;
    }

    private Utilisateur mapDoc(QueryDocumentSnapshot doc) {
        Utilisateur u = new Utilisateur();
        u.setId(doc.getId());
        u.setNom(doc.getString("nom"));
        u.setEmail(doc.getString("email"));
        u.setPasswordHash(doc.getString("passwordHash"));
        Long created = doc.getLong("createdAt");
        u.setCreatedAt(created != null ? created : 0L);
        return u;
    }
}
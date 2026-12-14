package org.example.fermeintelegente.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.example.fermeintelegente.model.Alerte;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ExecutionException;

@Repository
public class AlerteFirestoreRepository {

    private static final String COLLECTION = "alertes";
    private final Firestore firestore;

    public AlerteFirestoreRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public List<Alerte> findAll() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION).get();
        List<QueryDocumentSnapshot> docs = future.get().getDocuments();

        List<Alerte> alertes = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            alertes.add(mapDoc(doc));
        }

        alertes.sort(Comparator.comparingLong(
                (Alerte a) -> a.getTimestamp() != null ? a.getTimestamp() : 0L
        ).reversed());
        return alertes;
    }

    public Alerte save(Alerte alerte) throws ExecutionException, InterruptedException {
        DocumentReference docRef = (alerte.getId() != null && !alerte.getId().isBlank())
                ? firestore.collection(COLLECTION).document(alerte.getId())
                : firestore.collection(COLLECTION).document();

        String id = docRef.getId();
        alerte.setId(id);

        long ts = (alerte.getTimestamp() != null && alerte.getTimestamp() > 0)
                ? alerte.getTimestamp()
                : System.currentTimeMillis();
        alerte.setTimestamp(ts);

        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("noeudId", alerte.getNoeudId());
        data.put("type", alerte.getType());
        data.put("niveau", alerte.getNiveau());
        data.put("message", alerte.getMessage());
        data.put("timestamp", ts);

        docRef.set(data).get();
        return alerte;
    }

    private Alerte mapDoc(QueryDocumentSnapshot doc) {
        Alerte a = new Alerte();
        a.setId(doc.getId());
        a.setNoeudId(doc.getString("noeudId"));
        a.setType(doc.getString("type"));
        a.setNiveau(doc.getString("niveau"));
        a.setMessage(doc.getString("message"));

        Long ts = doc.getLong("timestamp");
        a.setTimestamp(ts != null ? ts : 0L);
        return a;
    }
}
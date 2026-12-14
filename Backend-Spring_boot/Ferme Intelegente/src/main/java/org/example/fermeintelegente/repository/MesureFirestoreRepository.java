package org.example.fermeintelegente.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.example.fermeintelegente.model.Mesure;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ExecutionException;

@Repository
public class MesureFirestoreRepository {

    private static final String COLLECTION = "mesures";
    private final Firestore firestore;

    public MesureFirestoreRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public List<Mesure> findAll() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION).get();
        List<QueryDocumentSnapshot> docs = future.get().getDocuments();

        List<Mesure> mesures = new ArrayList<>();
        for (QueryDocumentSnapshot doc : docs) {
            mesures.add(mapDoc(doc));
        }

        mesures.sort(Comparator.comparingLong(
                (Mesure m) -> m.getTimestamp() != null ? m.getTimestamp() : 0L
        ).reversed());
        return mesures;
    }

    public Mesure save(Mesure mesure) throws ExecutionException, InterruptedException {
        DocumentReference docRef = (mesure.getId() != null && !mesure.getId().isBlank())
                ? firestore.collection(COLLECTION).document(mesure.getId())
                : firestore.collection(COLLECTION).document();

        String id = docRef.getId();
        mesure.setId(id);

        long ts = (mesure.getTimestamp() != null && mesure.getTimestamp() > 0)
                ? mesure.getTimestamp()
                : System.currentTimeMillis();
        mesure.setTimestamp(ts);

        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("noeudId", mesure.getNoeudId());
        data.put("zone", mesure.getZone());
        data.put("temperature", mesure.getTemperature());
        data.put("humiditeSol", mesure.getHumiditeSol());
        data.put("luminosite", mesure.getLuminosite());
        data.put("son", mesure.getSon());
        data.put("timestamp", ts);

        docRef.set(data).get();
        return mesure;
    }

    private Mesure mapDoc(QueryDocumentSnapshot doc) {
        Mesure m = new Mesure();
        m.setId(doc.getId());
        m.setNoeudId(doc.getString("noeudId"));
        m.setZone(doc.getString("zone"));
        m.setTemperature(doc.getDouble("temperature"));
        m.setHumiditeSol(doc.getDouble("humiditeSol"));
        m.setLuminosite(doc.getDouble("luminosite"));
        m.setSon(doc.getDouble("son"));

        Long ts = doc.getLong("timestamp");
        m.setTimestamp(ts != null ? ts : 0L);
        return m;
    }
}
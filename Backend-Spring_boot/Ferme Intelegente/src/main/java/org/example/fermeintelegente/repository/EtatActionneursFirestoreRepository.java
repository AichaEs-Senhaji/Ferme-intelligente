package org.example.fermeintelegente.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import org.example.fermeintelegente.model.EtatActionneurs;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Repository
public class EtatActionneursFirestoreRepository {

    private static final String COLLECTION = "etats_actionneurs";
    private final Firestore firestore;

    public EtatActionneursFirestoreRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public EtatActionneurs findByNoeudIdOrCreateDefault(String noeudId)
            throws ExecutionException, InterruptedException {
        String id = (noeudId == null || noeudId.isBlank()) ? "NODE-01" : noeudId.trim();
        DocumentReference docRef = firestore.collection(COLLECTION).document(id);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        DocumentSnapshot snap = future.get();

        if (!snap.exists()) {
            EtatActionneurs defaut = new EtatActionneurs(
                    id, false, false, false, System.currentTimeMillis()
            );
            return save(defaut);
        }

        return mapSnapshot(snap, id);
    }

    public EtatActionneurs save(EtatActionneurs etat) throws ExecutionException, InterruptedException {
        String id = (etat.getNoeudId() == null || etat.getNoeudId().isBlank())
                ? "NODE-01"
                : etat.getNoeudId().trim();
        etat.setNoeudId(id);

        long updatedAt = (etat.getUpdatedAt() != null && etat.getUpdatedAt() > 0)
                ? etat.getUpdatedAt()
                : System.currentTimeMillis();
        etat.setUpdatedAt(updatedAt);

        Map<String, Object> data = new HashMap<>();
        data.put("noeudId", id);
        data.put("irrigation", etat.isIrrigation());
        data.put("eclairage", etat.isEclairage());
        data.put("ventilation", etat.isVentilation());
        data.put("updatedAt", updatedAt);

        firestore.collection(COLLECTION).document(id).set(data).get();
        return etat;
    }

    private EtatActionneurs mapSnapshot(DocumentSnapshot snap, String fallbackNoeudId) {
        EtatActionneurs etat = new EtatActionneurs();
        String noeud = snap.getString("noeudId");
        etat.setNoeudId((noeud != null && !noeud.isBlank()) ? noeud : fallbackNoeudId);

        Boolean irr = snap.getBoolean("irrigation");
        etat.setIrrigation(irr != null && irr);

        Boolean ecl = snap.getBoolean("eclairage");
        etat.setEclairage(ecl != null && ecl);

        Boolean vent = snap.getBoolean("ventilation");
        etat.setVentilation(vent != null && vent);

        Long updatedAt = snap.getLong("updatedAt");
        etat.setUpdatedAt(updatedAt != null ? updatedAt : System.currentTimeMillis());
        return etat;
    }
}
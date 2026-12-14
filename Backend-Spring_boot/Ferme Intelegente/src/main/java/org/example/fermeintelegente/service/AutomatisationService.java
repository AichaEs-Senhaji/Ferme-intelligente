package org.example.fermeintelegente.service;

import org.example.fermeintelegente.config.SeuilsProperties;
import org.example.fermeintelegente.model.Alerte;
import org.example.fermeintelegente.model.EtatActionneurs;
import org.example.fermeintelegente.model.Mesure;
import org.example.fermeintelegente.repository.AlerteFirestoreRepository;
import org.example.fermeintelegente.repository.EtatActionneursFirestoreRepository;
import org.example.fermeintelegente.repository.MesureFirestoreRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ExecutionException;

@Service
public class AutomatisationService {

    private final MesureFirestoreRepository mesureRepository;
    private final AlerteFirestoreRepository alerteRepository;
    private final EtatActionneursFirestoreRepository etatActionneursRepository;
    private final SeuilsProperties seuils;

    public AutomatisationService(
            MesureFirestoreRepository mesureRepository,
            AlerteFirestoreRepository alerteRepository,
            EtatActionneursFirestoreRepository etatActionneursRepository,
            SeuilsProperties seuils) {
        this.mesureRepository = mesureRepository;
        this.alerteRepository = alerteRepository;
        this.etatActionneursRepository = etatActionneursRepository;
        this.seuils = seuils;
    }

    public List<Mesure> getToutesLesMesures() throws ExecutionException, InterruptedException {
        List<Mesure> mesures = mesureRepository.findAll();
        mesures.sort(Comparator.comparingLong(
                (Mesure m) -> m.getTimestamp() != null ? m.getTimestamp() : 0L
        ).reversed());
        return mesures;
    }

    public List<Alerte> getToutesLesAlertes() throws ExecutionException, InterruptedException {
        return alerteRepository.findAll();
    }

    public EtatActionneurs getEtatNoeud(String noeudId) throws ExecutionException, InterruptedException {
        return etatActionneursRepository.findByNoeudIdOrCreateDefault(noeudId);
    }

    public EtatActionneurs updateActionneur(String noeudId, Map<String, Object> updates)
            throws ExecutionException, InterruptedException {
        EtatActionneurs etat = etatActionneursRepository.findByNoeudIdOrCreateDefault(noeudId);

        if (updates.containsKey("irrigation")) {
            etat.setIrrigation(Boolean.TRUE.equals(updates.get("irrigation")));
        }
        if (updates.containsKey("eclairage")) {
            etat.setEclairage(Boolean.TRUE.equals(updates.get("eclairage")));
        }
        if (updates.containsKey("ventilation")) {
            etat.setVentilation(Boolean.TRUE.equals(updates.get("ventilation")));
        }

        etat.setUpdatedAt(System.currentTimeMillis());
        return etatActionneursRepository.save(etat);
    }

    public Map<String, Object> traiterNouvelleMesure(Mesure mesure)
            throws ExecutionException, InterruptedException {
        long now = (mesure.getTimestamp() != null && mesure.getTimestamp() > 0)
                ? mesure.getTimestamp()
                : System.currentTimeMillis();

        String noeud = (mesure.getNoeudId() != null && !mesure.getNoeudId().isBlank())
                ? mesure.getNoeudId().trim()
                : "NODE-01";

        String zone = (mesure.getZone() != null && !mesure.getZone().isBlank())
                ? mesure.getZone().trim()
                : "ZONE-1";

        mesure.setNoeudId(noeud);
        mesure.setZone(zone);
        mesure.setTimestamp(now);

        Mesure savedMesure = mesureRepository.save(mesure);

        EtatActionneurs etat = etatActionneursRepository.findByNoeudIdOrCreateDefault(noeud);
        List<Alerte> nouvellesAlertes = new ArrayList<>();

        if (savedMesure.getTemperature() != null && savedMesure.getTemperature() > seuils.getTemperatureMax()) {
            etat.setVentilation(true);
            nouvellesAlertes.add(alerteRepository.save(new Alerte(
                    null,
                    noeud,
                    "TEMPERATURE",
                    "CRITIQUE",
                    "Température élevée (" + savedMesure.getTemperature() + " °C) : ventilation activée",
                    now
            )));
        }

        if (savedMesure.getHumiditeSol() != null && savedMesure.getHumiditeSol() < seuils.getHumiditeMin()) {
            etat.setIrrigation(true);
            nouvellesAlertes.add(alerteRepository.save(new Alerte(
                    null,
                    noeud,
                    "HUMIDITE",
                    "CRITIQUE",
                    "Humidité du sol faible (" + savedMesure.getHumiditeSol() + " %) : irrigation activée",
                    now
            )));
        }

        if (savedMesure.getLuminosite() != null && savedMesure.getLuminosite() < seuils.getLuminositeMin()) {
            etat.setEclairage(true);
            nouvellesAlertes.add(alerteRepository.save(new Alerte(
                    null,
                    noeud,
                    "LUMINOSITE",
                    "WARNING",
                    "Luminosité faible (" + savedMesure.getLuminosite() + " lux) : éclairage allumé",
                    now
            )));
        }

        if (savedMesure.getSon() != null && savedMesure.getSon() > seuils.getSonMax()) {
            nouvellesAlertes.add(alerteRepository.save(new Alerte(
                    null,
                    noeud,
                    "SON",
                    "WARNING",
                    "Niveau sonore élevé (" + savedMesure.getSon() + " dB)",
                    now
            )));
        }

        etat.setUpdatedAt(now);
        EtatActionneurs savedEtat = etatActionneursRepository.save(etat);

        return Map.of(
                "mesure", savedMesure,
                "etat", savedEtat,
                "alertes", nouvellesAlertes
        );
    }
}
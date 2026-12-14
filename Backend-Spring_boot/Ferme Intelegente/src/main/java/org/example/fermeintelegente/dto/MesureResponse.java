package org.example.fermeintelegente.dto;

import java.util.List;

public record MesureResponse(
        String id,
        String capteurId,
        double humidite,
        double luminosite,
        Double temperature,
        long timestamp,
        boolean alerte,
        String etat,
        List<String> alertes
) {
}
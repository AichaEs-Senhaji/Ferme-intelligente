package org.example.fermeintelegente.dto;

import jakarta.validation.constraints.NotNull;

public record MesureRequest(
        String capteurId,
        @NotNull Double humidite,
        @NotNull Double luminosite,
        Double temperature,
        Long timestamp
) {
}

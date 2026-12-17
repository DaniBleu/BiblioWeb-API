package com.biblioweb.api.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record LivreRequest(
        @NotBlank(message = "Le titre est obligatoire") String titre,
        @NotBlank(message = "L'auteur est obligatoire") String auteur,
        String categorie,
        @Min(value = 1000, message = "L'année doit être au moins 1000")
        @Max(value = 2100, message = "L'année doit être au plus 2100") int annee,
        boolean disponible
) {
    public LivreRequest(String titre, String auteur, int annee, boolean disponible) {
        this(titre, auteur, "Non classé", annee, disponible);
    }
}

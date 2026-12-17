package com.biblioweb.api.model;

public record Livre(
        Long id,
        String titre,
        String auteur,
        String categorie,
        int annee,
        boolean disponible
) {
    public Livre(Long id, String titre, String auteur, int annee, boolean disponible) {
        this(id, titre, auteur, "Non classé", annee, disponible);
    }
}
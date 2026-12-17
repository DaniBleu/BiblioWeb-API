package com.biblioweb.api.model;

public record Livre(
        Long id,
        String titre,
        String auteur,
        String categorie,
        int annee,
        boolean disponible
) { }
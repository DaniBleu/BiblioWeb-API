package com.biblioweb.api.model;

public record LivreResponse(
        Long id,
        String titre,
        String auteur,
        String categorie,
        int annee,
        boolean disponible
) {
    public static LivreResponse de(Livre livre) {
        return new LivreResponse(
                livre.getId(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getCategorie(),
                livre.getAnnee(),
                livre.isDisponible()
        );
    }
}

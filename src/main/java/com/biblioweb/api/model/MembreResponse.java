package com.biblioweb.api.model;

public record MembreResponse(
        Long id,
        String nom,
        String email,
        int anneeInscription
) {
    public static MembreResponse de(Membre membre) {
        return new MembreResponse(
                membre.getId(),
                membre.getNom(),
                membre.getEmail(),
                membre.getAnneeInscription()
        );
    }
}

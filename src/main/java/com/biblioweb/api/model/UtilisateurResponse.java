package com.biblioweb.api.model;

public record UtilisateurResponse(Long id, String email, String role) {

    public static UtilisateurResponse de(Utilisateur utilisateur) {
        return new UtilisateurResponse(
                utilisateur.getId(),
                utilisateur.getEmail(),
                utilisateur.getRole()
        );
    }
}

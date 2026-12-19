package com.biblioweb.api.model;

import java.time.LocalDate;

public record EmpruntResponse(
        Long id,
        Long livreId,
        Long membreId,
        LocalDate dateEmprunt,
        LocalDate dateRetour
) {
    public static EmpruntResponse de(Emprunt emprunt) {
        return new EmpruntResponse(
                emprunt.getId(),
                emprunt.getLivre().getId(),
                emprunt.getMembre().getId(),
                emprunt.getDateEmprunt(),
                emprunt.getDateRetour()
        );
    }
}

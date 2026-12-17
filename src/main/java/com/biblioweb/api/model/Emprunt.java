package com.biblioweb.api.model;

import java.time.LocalDate;

public record Emprunt(
        Long id,
        Long livreId,
        Long membreId,
        LocalDate dateEmprunt
) {
}

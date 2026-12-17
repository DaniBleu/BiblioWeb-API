package com.biblioweb.api.model;

import jakarta.validation.constraints.NotNull;

public record EmpruntRequest(
        @NotNull(message = "L'identifiant du livre est obligatoire") Long livreId,
        @NotNull(message = "L'identifiant du membre est obligatoire") Long membreId
) {
}

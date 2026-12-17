package com.biblioweb.api.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record MembreRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Le format de l'email est invalide") String email,
        @Min(value = 2000, message = "L'année d'inscription doit être au moins 2000")
        int anneeInscription
) {
}

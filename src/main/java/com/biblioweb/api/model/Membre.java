package com.biblioweb.api.model;

public record Membre(
        Long id,
        String nom,
        String email,
        int anneeInscription
) { }
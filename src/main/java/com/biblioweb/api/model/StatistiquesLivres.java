package com.biblioweb.api.model;

public record StatistiquesLivres(
        int nombreTotal,
        int nombreDisponibles,
        int nombreEmpruntes,
        double anneeMoyennePublication
) { }
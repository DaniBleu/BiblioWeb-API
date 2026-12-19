package com.biblioweb.api.model;

public record StatistiquesLivres(
        long nombreTotal,
        long nombreDisponibles,
        long nombreEmpruntes,
        double anneeMoyennePublication
) { }
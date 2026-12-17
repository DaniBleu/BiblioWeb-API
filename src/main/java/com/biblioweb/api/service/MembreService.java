package com.biblioweb.api.service;

import com.biblioweb.api.model.Membre;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MembreService {

    private final List<Membre> membres = new ArrayList<>(List.of(
            new Membre(1L, "Jean Dupont", "jean@gmail.com", 2024),
            new Membre(2L, "Marie Martin", "marie@gmail.com", 2025),
            new Membre(3L, "Paul Bernard", "paul@gmail.com", 2026)
    ));

    public List<Membre> trouverTous() {
        return membres;
    }

    public Optional<Membre> trouverParId(Long id) {
        return membres.stream()
                .filter(membre -> membre.id().equals(id))
                .findFirst();
    }
}
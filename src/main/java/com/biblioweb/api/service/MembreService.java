package com.biblioweb.api.service;

import com.biblioweb.api.model.Membre;
import com.biblioweb.api.model.MembreRequest;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MembreService {

    private final AtomicLong compteur = new AtomicLong(3);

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

    public Membre creer(MembreRequest requete) {
        Membre membre = new Membre(
                compteur.incrementAndGet(),
                requete.nom(),
                requete.email(),
                requete.anneeInscription()
        );
        membres.add(membre);
        return membre;
    }

    public Membre modifier(Long id, MembreRequest requete) {
        Membre existant = trouverParId(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Membre", id));
        Membre misAJour = new Membre(
                id,
                requete.nom(),
                requete.email(),
                requete.anneeInscription()
        );
        membres.set(membres.indexOf(existant), misAJour);
        return misAJour;
    }

    public void supprimer(Long id) {
        Membre existant = trouverParId(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Membre", id));
        membres.remove(existant);
    }
}
package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import com.biblioweb.api.model.Emprunt;
import com.biblioweb.api.model.EmpruntRequest;
import com.biblioweb.api.model.Livre;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class EmpruntService {

    private final LivreService livreService;
    private final MembreService membreService;
    private final List<Emprunt> emprunts = new ArrayList<>();
    private final AtomicLong compteur = new AtomicLong();

    public EmpruntService(LivreService livreService, MembreService membreService) {
        this.livreService = livreService;
        this.membreService = membreService;
    }

    public List<Emprunt> trouverTous() {
        return emprunts;
    }

    public Emprunt creer(EmpruntRequest requete) {
        Livre livre = livreService.trouverParId(requete.livreId())
                .orElseThrow(() -> new RessourceIntrouvableException("Livre", requete.livreId()));

        membreService.trouverParId(requete.membreId())
                .orElseThrow(() -> new RessourceIntrouvableException("Membre", requete.membreId()));

        if (!livre.disponible()) {
            throw new ConflitMetierException("Le livre " + livre.id() + " est déjà emprunté");
        }

        livreService.marquerIndisponible(livre.id());
        Emprunt emprunt = new Emprunt(
                compteur.incrementAndGet(),
                requete.livreId(),
                requete.membreId(),
                LocalDate.now()
        );
        emprunts.add(emprunt);
        return emprunt;
    }
}

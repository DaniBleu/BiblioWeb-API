package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import com.biblioweb.api.model.Emprunt;
import com.biblioweb.api.model.EmpruntRequest;
import com.biblioweb.api.model.EmpruntResponse;
import com.biblioweb.api.model.Livre;
import com.biblioweb.api.model.Membre;
import com.biblioweb.api.repository.EmpruntRepository;
import com.biblioweb.api.repository.LivreRepository;
import com.biblioweb.api.repository.MembreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmpruntService {

    private static final long LIMITE_EMPRUNTS_ACTIFS = 3;

    private final EmpruntRepository empruntRepository;
    private final LivreRepository livreRepository;
    private final MembreRepository membreRepository;

    public EmpruntService(
            EmpruntRepository empruntRepository,
            LivreRepository livreRepository,
            MembreRepository membreRepository
    ) {
        this.empruntRepository = empruntRepository;
        this.livreRepository = livreRepository;
        this.membreRepository = membreRepository;
    }

    public List<EmpruntResponse> trouverTous() {
        return empruntRepository.findAll().stream().map(EmpruntResponse::de).toList();
    }

    @Transactional
    public EmpruntResponse creer(EmpruntRequest requete) {
        Livre livre = livreRepository.findById(requete.livreId())
                .orElseThrow(() -> new RessourceIntrouvableException("Livre", requete.livreId()));
        Membre membre = membreRepository.findById(requete.membreId())
                .orElseThrow(() -> new RessourceIntrouvableException("Membre", requete.membreId()));

        if (!livre.isDisponible()) {
            throw new ConflitMetierException("Le livre " + livre.getId() + " est déjà emprunté");
        }
        if (empruntRepository.countByMembre_IdAndDateRetourIsNull(membre.getId())
                >= LIMITE_EMPRUNTS_ACTIFS) {
            throw new ConflitMetierException("Le membre " + membre.getId() + " a atteint la limite de 3 emprunts actifs");
        }

        livre.setDisponible(false);
        Emprunt emprunt = empruntRepository.save(new Emprunt(livre, membre, LocalDate.now()));
        return EmpruntResponse.de(emprunt);
    }

    @Transactional
    public EmpruntResponse retourner(Long id) {
        Emprunt emprunt = empruntRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Emprunt", id));
        if (emprunt.getDateRetour() != null) {
            throw new ConflitMetierException("L'emprunt " + id + " a déjà été retourné");
        }

        emprunt.retourner(LocalDate.now());
        emprunt.getLivre().setDisponible(true);
        return EmpruntResponse.de(emprunt);
    }
}

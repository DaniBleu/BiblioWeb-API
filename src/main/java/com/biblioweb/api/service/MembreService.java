package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import com.biblioweb.api.model.Membre;
import com.biblioweb.api.model.MembreRequest;
import com.biblioweb.api.model.MembreResponse;
import com.biblioweb.api.repository.MembreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MembreService {

    private final MembreRepository repository;

    public MembreService(MembreRepository repository) {
        this.repository = repository;
    }

    public List<MembreResponse> trouverTous(String nom) {
        List<Membre> membres = nom == null || nom.isBlank()
                ? repository.findAll()
                : repository.findByNomContainingIgnoreCase(nom.trim());
        return membres.stream().map(MembreResponse::de).toList();
    }

    public MembreResponse trouverParId(Long id) {
        return MembreResponse.de(chercher(id));
    }

    @Transactional
    public MembreResponse creer(MembreRequest requete) {
        if (repository.existsByEmailIgnoreCase(requete.email())) {
            throw new ConflitMetierException("Cet email est déjà utilisé : " + requete.email());
        }
        Membre membre = new Membre(requete.nom(), requete.email(), requete.anneeInscription());
        return MembreResponse.de(repository.save(membre));
    }

    @Transactional
    public MembreResponse modifier(Long id, MembreRequest requete) {
        Membre membre = chercher(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(requete.email(), id)) {
            throw new ConflitMetierException("Cet email est déjà utilisé : " + requete.email());
        }
        membre.modifier(requete.nom(), requete.email(), requete.anneeInscription());
        return MembreResponse.de(membre);
    }

    @Transactional
    public void supprimer(Long id) {
        repository.delete(chercher(id));
    }

    private Membre chercher(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Membre", id));
    }
}

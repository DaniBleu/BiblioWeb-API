package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import com.biblioweb.api.model.Livre;
import com.biblioweb.api.model.LivreRequest;
import com.biblioweb.api.model.LivreResponse;
import com.biblioweb.api.model.PageResponse;
import com.biblioweb.api.model.StatistiquesLivres;
import com.biblioweb.api.repository.LivreRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LivreService {

    private static final Set<String> CHAMPS_TRI_AUTORISES = Set.of("titre", "auteur", "annee");

    private final LivreRepository repository;

    public LivreService(LivreRepository repository) {
        this.repository = repository;
    }

    public PageResponse<LivreResponse> paginer(
            String recherche,
            String titre,
            String categorie,
            Boolean disponible,
            int page,
            int taille,
            String tri,
            List<Long> ids
    ) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le numéro de page ne peut pas être négatif.");
        }
        if (taille < 1 || taille > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La taille de page doit être comprise entre 1 et 50.");
        }
        if (tri == null || !CHAMPS_TRI_AUTORISES.contains(tri)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le champ de tri doit être titre, auteur ou annee.");
        }

        Pageable pageable = PageRequest.of(page, taille, Sort.by(tri));
        if (ids != null && ids.isEmpty()) {
            return PageResponse.de(Page.<Livre>empty(pageable).map(LivreResponse::de));
        }

        Page<Livre> resultat;
        if (estVide(recherche) && estVide(titre) && estVide(categorie)
                && disponible == null && ids == null) {
            resultat = repository.findAll(pageable);
        } else if (estVide(recherche) && estVide(categorie) && ids == null) {
            String filtreTitre = normaliser(titre);
            if (filtreTitre != null && disponible != null) {
                resultat = repository.findByTitreContainingIgnoreCaseAndDisponible(
                        filtreTitre, disponible, pageable);
            } else if (filtreTitre != null) {
                resultat = repository.findByTitreContainingIgnoreCase(filtreTitre, pageable);
            } else if (disponible != null) {
                resultat = repository.findByDisponible(disponible, pageable);
            } else {
                resultat = repository.findAll(pageable);
            }
        } else {
            Specification<Livre> criteres = (root, query, builder) -> {
                List<Predicate> predicates = new ArrayList<>();

                if (!estVide(recherche)) {
                    String terme = "%" + recherche.trim().toLowerCase(Locale.ROOT) + "%";
                    predicates.add(builder.or(
                            builder.like(builder.lower(root.get("titre")), terme),
                            builder.like(builder.lower(root.get("auteur")), terme)
                    ));
                }
                if (!estVide(titre)) {
                    predicates.add(builder.like(
                            builder.lower(root.get("titre")),
                            "%" + titre.trim().toLowerCase(Locale.ROOT) + "%"
                    ));
                }
                if (!estVide(categorie)) {
                    predicates.add(builder.equal(root.get("categorie"), categorie.trim()));
                }
                if (disponible != null) {
                    predicates.add(builder.equal(root.get("disponible"), disponible));
                }
                if (ids != null) {
                    predicates.add(root.get("id").in(ids));
                }

                return builder.and(predicates.toArray(Predicate[]::new));
            };
            resultat = repository.findAll(criteres, pageable);
        }

        return PageResponse.de(resultat.map(LivreResponse::de));
    }

    public List<LivreResponse> trouverTous(String titre, Boolean disponible) {
        List<Livre> livres;
        if (titre != null && disponible != null) {
            livres = repository.findByTitreContainingIgnoreCaseAndDisponible(titre, disponible);
        } else if (titre != null && !titre.isBlank()) {
            livres = repository.findByTitreContainingIgnoreCase(titre);
        } else if (disponible != null) {
            livres = repository.findByDisponible(disponible);
        } else {
            livres = repository.findAll();
        }
        return livres.stream().map(LivreResponse::de).toList();
    }

    public LivreResponse trouverParId(Long id) {
        return LivreResponse.de(chercher(id));
    }

    public StatistiquesLivres obtenirStatistiques() {
        Double moyenne = repository.moyenneAnneePublication();
        return new StatistiquesLivres(
                repository.count(),
                repository.countByDisponibleTrue(),
                repository.countByDisponibleFalse(),
                moyenne == null ? 0.0 : moyenne
        );
    }

    @Transactional
    public LivreResponse creer(LivreRequest requete) {
        if (repository.existsByTitreIgnoreCaseAndAuteurIgnoreCase(requete.titre(), requete.auteur())) {
            throw new ConflitMetierException(
                    "Ce livre existe déjà : " + requete.titre() + " de " + requete.auteur()
            );
        }
        Livre livre = new Livre(
                requete.titre(),
                requete.auteur(),
                requete.categorie(),
                requete.annee(),
                requete.disponible()
        );
        return LivreResponse.de(repository.save(livre));
    }

    @Transactional
    public LivreResponse modifier(Long id, LivreRequest requete) {
        Livre livre = chercher(id);
        if (repository.existsByTitreIgnoreCaseAndAuteurIgnoreCaseAndIdNot(
                requete.titre(), requete.auteur(), id)) {
            throw new ConflitMetierException(
                    "Ce livre existe déjà : " + requete.titre() + " de " + requete.auteur()
            );
        }
        livre.modifier(
                requete.titre(),
                requete.auteur(),
                requete.categorie(),
                requete.annee(),
                requete.disponible()
        );
        return LivreResponse.de(livre);
    }

    @Transactional
    public void supprimer(Long id) {
        repository.delete(chercher(id));
    }

    private Livre chercher(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livre", id));
    }

    private boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }

    private String normaliser(String valeur) {
        return estVide(valeur) ? null : valeur.trim();
    }
}

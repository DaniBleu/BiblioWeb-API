package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import com.biblioweb.api.model.Livre;
import com.biblioweb.api.model.LivreRequest;
import com.biblioweb.api.model.LivreResponse;
import com.biblioweb.api.repository.LivreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivreServiceTest {

    @Mock
    private LivreRepository repository;

    @InjectMocks
    private LivreService service;

    @Test
    void creer_enregistre_un_livre() {
        LivreRequest requete = new LivreRequest("Sous l'orage", "Seydou Badian", 1957, true);
        when(repository.existsByTitreIgnoreCaseAndAuteurIgnoreCase("Sous l'orage", "Seydou Badian"))
                .thenReturn(false);
        when(repository.save(any(Livre.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LivreResponse resultat = service.creer(requete);

        assertThat(resultat.titre()).isEqualTo("Sous l'orage");
        assertThat(resultat.categorie()).isEqualTo("Non classé");
        verify(repository).save(any(Livre.class));
    }

    @Test
    void creer_refuse_un_doublon() {
        LivreRequest requete = new LivreRequest("Les Misérables", "Victor Hugo", 1862, true);
        when(repository.existsByTitreIgnoreCaseAndAuteurIgnoreCase("Les Misérables", "Victor Hugo"))
                .thenReturn(true);

        assertThrows(ConflitMetierException.class, () -> service.creer(requete));

        verify(repository, never()).save(any(Livre.class));
    }

    @Test
    void trouverParId_refuse_un_livre_absent() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.trouverParId(99L));
    }

    @Test
    void modifier_met_a_jour_le_livre_charge() {
        Livre existant = new Livre("Ancien titre", "Auteur", "Littérature", 2000, true);
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.existsByTitreIgnoreCaseAndAuteurIgnoreCaseAndIdNot(
                "Nouveau titre", "Auteur", 1L)).thenReturn(false);

        LivreResponse resultat = service.modifier(
                1L, new LivreRequest("Nouveau titre", "Auteur", "Littérature", 2001, false));

        assertThat(resultat.titre()).isEqualTo("Nouveau titre");
        assertThat(resultat.annee()).isEqualTo(2001);
        assertThat(resultat.disponible()).isFalse();
        verify(repository, never()).save(any(Livre.class));
    }

    @Test
    void paginer_retourne_les_metadonnees_dune_page_vide() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("titre"));
        when(repository.findAll(pageable)).thenReturn(Page.empty(pageable));

        var resultat = service.paginer(null, null, null, null, 0, 2, "titre", null);

        assertThat(resultat.contenu()).isEmpty();
        assertThat(resultat.page()).isZero();
        assertThat(resultat.total()).isZero();
        assertThat(resultat.totalPages()).isZero();
    }

    @Test
    void paginer_preserve_les_metadonnees_de_la_derniere_page() {
        Pageable pageable = PageRequest.of(2, 2, Sort.by("titre"));
        Livre dernierLivre = new Livre("Titre", "Auteur", 2000, true);
        when(repository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(dernierLivre), pageable, 5));

        var resultat = service.paginer(null, null, null, null, 2, 2, "titre", null);

        assertThat(resultat.contenu()).hasSize(1);
        assertThat(resultat.page()).isEqualTo(2);
        assertThat(resultat.taille()).isEqualTo(2);
        assertThat(resultat.total()).isEqualTo(5);
        assertThat(resultat.totalPages()).isEqualTo(3);
    }

    @Test
    void paginer_refuse_un_tri_non_autorise() {
        assertThrows(ResponseStatusException.class,
                () -> service.paginer(null, null, null, null, 0, 5, "email", null));
    }

    @Test
    void statistiques_retournent_une_moyenne_nulle_si_la_table_est_vide() {
        when(repository.moyenneAnneePublication()).thenReturn(null);

        var resultat = service.obtenirStatistiques();

        assertThat(resultat.nombreTotal()).isZero();
        assertThat(resultat.anneeMoyennePublication()).isZero();
    }
}

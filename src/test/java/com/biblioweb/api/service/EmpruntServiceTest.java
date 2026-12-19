package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import com.biblioweb.api.model.Emprunt;
import com.biblioweb.api.model.EmpruntRequest;
import com.biblioweb.api.model.Livre;
import com.biblioweb.api.model.Membre;
import com.biblioweb.api.repository.EmpruntRepository;
import com.biblioweb.api.repository.LivreRepository;
import com.biblioweb.api.repository.MembreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmpruntServiceTest {

    @Mock
    private EmpruntRepository empruntRepository;

    @Mock
    private LivreRepository livreRepository;

    @Mock
    private MembreRepository membreRepository;

    @InjectMocks
    private EmpruntService service;

    @Test
    void creer_emprunt_le_livre_et_le_rend_indisponible() {
        Livre livre = livre(1L, true);
        Membre membre = membre(2L);
        when(livreRepository.findById(1L)).thenReturn(Optional.of(livre));
        when(membreRepository.findById(2L)).thenReturn(Optional.of(membre));
        when(empruntRepository.countByMembre_IdAndDateRetourIsNull(2L)).thenReturn(0L);
        when(empruntRepository.save(any(Emprunt.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var resultat = service.creer(new EmpruntRequest(1L, 2L));

        assertThat(resultat.dateEmprunt()).isEqualTo(LocalDate.now());
        assertThat(livre.isDisponible()).isFalse();
        verify(empruntRepository).save(any(Emprunt.class));
    }

    @Test
    void creer_est_autorise_si_le_membre_a_deux_emprunts_actifs() {
        Livre livre = livre(1L, true);
        when(livreRepository.findById(1L)).thenReturn(Optional.of(livre));
        when(membreRepository.findById(2L)).thenReturn(Optional.of(membre(2L)));
        when(empruntRepository.countByMembre_IdAndDateRetourIsNull(2L)).thenReturn(2L);
        when(empruntRepository.save(any(Emprunt.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.creer(new EmpruntRequest(1L, 2L));

        assertThat(livre.isDisponible()).isFalse();
        verify(empruntRepository).save(any(Emprunt.class));
    }

    @Test
    void creer_refuse_un_livre_indisponible() {
        Livre livre = livre(1L, false);
        when(livreRepository.findById(1L)).thenReturn(Optional.of(livre));
        when(membreRepository.findById(2L))
                .thenReturn(Optional.of(membre(2L)));

        assertThrows(ConflitMetierException.class,
                () -> service.creer(new EmpruntRequest(1L, 2L)));

        verify(empruntRepository, never()).save(any(Emprunt.class));
    }

    @Test
    void creer_refuse_un_membre_ayant_deja_trois_emprunts_actifs() {
        when(livreRepository.findById(1L))
                .thenReturn(Optional.of(livre(1L, true)));
        when(membreRepository.findById(2L))
                .thenReturn(Optional.of(membre(2L)));
        when(empruntRepository.countByMembre_IdAndDateRetourIsNull(2L)).thenReturn(3L);

        assertThrows(ConflitMetierException.class,
                () -> service.creer(new EmpruntRequest(1L, 2L)));

        verify(empruntRepository, never()).save(any(Emprunt.class));
    }

    @Test
    void creer_refuse_un_livre_inconnu() {
        when(livreRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.creer(new EmpruntRequest(999L, 2L)));

        verify(empruntRepository, never()).save(any(Emprunt.class));
    }

    @Test
    void creer_refuse_un_membre_inconnu() {
        when(livreRepository.findById(1L))
                .thenReturn(Optional.of(livre(1L, true)));
        when(membreRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class,
                () -> service.creer(new EmpruntRequest(1L, 999L)));

        verify(empruntRepository, never()).save(any(Emprunt.class));
    }

    @Test
    void retourner_un_emprunt_reactive_le_livre() {
        Livre livre = livre(1L, false);
        Membre membre = membre(2L);
        Emprunt emprunt = new Emprunt(livre, membre, LocalDate.now().minusDays(1));
        when(empruntRepository.findById(1L)).thenReturn(Optional.of(emprunt));

        var resultat = service.retourner(1L);

        assertThat(resultat.dateRetour()).isEqualTo(LocalDate.now());
        assertThat(livre.isDisponible()).isTrue();
    }

    @Test
    void retourner_refuse_un_emprunt_deja_rendu() {
        Livre livre = livre(1L, true);
        Membre membre = membre(2L);
        Emprunt emprunt = new Emprunt(livre, membre, LocalDate.now().minusDays(2));
        emprunt.retourner(LocalDate.now().minusDays(1));
        when(empruntRepository.findById(1L)).thenReturn(Optional.of(emprunt));

        assertThrows(ConflitMetierException.class, () -> service.retourner(1L));
    }

    private Livre livre(Long id, boolean disponible) {
        Livre livre = new Livre("Livre", "Auteur", 2000, disponible);
        ReflectionTestUtils.setField(livre, "id", id);
        return livre;
    }

    private Membre membre(Long id) {
        Membre membre = new Membre("Membre", "membre@example.com", 2024);
        ReflectionTestUtils.setField(membre, "id", id);
        return membre;
    }
}

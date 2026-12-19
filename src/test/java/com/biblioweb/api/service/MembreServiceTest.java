package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import com.biblioweb.api.model.Membre;
import com.biblioweb.api.model.MembreRequest;
import com.biblioweb.api.repository.MembreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MembreServiceTest {

    @Mock
    private MembreRepository repository;

    @InjectMocks
    private MembreService service;

    @Test
    void creer_enregistre_un_membre() {
        MembreRequest requete = new MembreRequest("Alice Test", "alice@example.com", 2024);
        when(repository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(false);
        when(repository.save(any(Membre.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var resultat = service.creer(requete);

        assertThat(resultat.email()).isEqualTo("alice@example.com");
        verify(repository).save(any(Membre.class));
    }

    @Test
    void creer_refuse_un_email_deja_utilise() {
        when(repository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(true);

        assertThrows(ConflitMetierException.class, () -> service.creer(
                new MembreRequest("Alice", "alice@example.com", 2024)));

        verify(repository, never()).save(any(Membre.class));
    }

    @Test
    void trouverParId_refuse_un_membre_absent() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> service.trouverParId(99L));
    }

    @Test
    void modifier_autorise_le_membre_a_conserver_son_propre_email() {
        Membre existant = new Membre("Alice", "alice@example.com", 2024);
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.existsByEmailIgnoreCaseAndIdNot("alice@example.com", 1L))
                .thenReturn(false);

        var resultat = service.modifier(
                1L, new MembreRequest("Alice Modifiée", "alice@example.com", 2025));

        assertThat(resultat.nom()).isEqualTo("Alice Modifiée");
        assertThat(resultat.email()).isEqualTo("alice@example.com");
        verify(repository, never()).save(any(Membre.class));
    }

    @Test
    void modifier_refuse_lemail_dun_autre_membre() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(new Membre("Alice", "alice@example.com", 2024)));
        when(repository.existsByEmailIgnoreCaseAndIdNot("jean@example.com", 1L))
                .thenReturn(true);

        assertThrows(ConflitMetierException.class, () -> service.modifier(
                1L, new MembreRequest("Alice", "jean@example.com", 2024)));
    }
}

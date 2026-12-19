package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.IdentifiantsInvalidesException;
import com.biblioweb.api.model.ConnexionRequest;
import com.biblioweb.api.model.InscriptionRequest;
import com.biblioweb.api.model.TokenResponse;
import com.biblioweb.api.model.Utilisateur;
import com.biblioweb.api.model.UtilisateurResponse;
import com.biblioweb.api.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UtilisateurRepository repository;

    @Mock
    private JwtEncoder jwtEncoder;

    private BCryptPasswordEncoder encodeur;
    private AuthService service;

    @BeforeEach
    void setUp() {
        encodeur = new BCryptPasswordEncoder();
        service = new AuthService(repository, encodeur, jwtEncoder, 60);
    }

    @Test
    void connecterRetourneUnBearerDuneHeurePourUnMotDePasseValide() {
        String motDePasse = "MotDePasse123";
        Utilisateur utilisateur = new Utilisateur(
                "membre@example.com",
                encodeur.encode(motDePasse),
                "MEMBRE"
        );
        when(repository.findByEmailIgnoreCase("membre@example.com"))
                .thenReturn(Optional.of(utilisateur));
        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jetonFactice());

        TokenResponse resultat = service.connecter(
                new ConnexionRequest("membre@example.com", motDePasse)
        );

        assertEquals("Bearer", resultat.type());
        assertEquals(3600, resultat.expireDansSecondes());
        assertEquals("jeton-factice", resultat.token());
        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void connecterRefuseUnMotDePasseIncorrect() {
        Utilisateur utilisateur = new Utilisateur(
                "membre@example.com",
                encodeur.encode("bon-mot-de-passe"),
                "MEMBRE"
        );
        when(repository.findByEmailIgnoreCase("membre@example.com"))
                .thenReturn(Optional.of(utilisateur));

        IdentifiantsInvalidesException exception = assertThrows(
                IdentifiantsInvalidesException.class,
                () -> service.connecter(new ConnexionRequest(
                        "membre@example.com",
                        "mauvais-mot-de-passe"
                ))
        );

        assertEquals("Email ou mot de passe incorrect", exception.getMessage());
        verify(jwtEncoder, never()).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void connecterUtiliseLeMemeMessagePourUnEmailInconnu() {
        when(repository.findByEmailIgnoreCase("inconnu@example.com"))
                .thenReturn(Optional.empty());

        IdentifiantsInvalidesException exception = assertThrows(
                IdentifiantsInvalidesException.class,
                () -> service.connecter(new ConnexionRequest(
                        "inconnu@example.com",
                        "mot-de-passe"
                ))
        );

        assertEquals("Email ou mot de passe incorrect", exception.getMessage());
        verify(jwtEncoder, never()).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void inscrireRefuseUnEmailDejaUtilise() {
        when(repository.existsByEmailIgnoreCase("membre@example.com")).thenReturn(true);

        assertThrows(
                ConflitMetierException.class,
                () -> service.inscrire(new InscriptionRequest(
                        "membre@example.com",
                        "MotDePasse123"
                ))
        );

        verify(repository, never()).save(any(Utilisateur.class));
    }

    @Test
    void inscrireEnregistreUnMotDePasseHacheEtAttribueLeRoleMembre() {
        when(repository.existsByEmailIgnoreCase("membre@example.com")).thenReturn(false);
        when(repository.save(any(Utilisateur.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<Utilisateur> utilisateurCapture = ArgumentCaptor.forClass(Utilisateur.class);

        UtilisateurResponse resultat = service.inscrire(new InscriptionRequest(
                " Membre@Example.com ",
                "MotDePasse123"
        ));

        verify(repository).save(utilisateurCapture.capture());
        Utilisateur enregistre = utilisateurCapture.getValue();
        assertEquals("membre@example.com", enregistre.getEmail());
        assertEquals("MEMBRE", enregistre.getRole());
        assertNotEquals("MotDePasse123", enregistre.getMotDePasse());
        assertTrue(encodeur.matches("MotDePasse123", enregistre.getMotDePasse()));
        assertEquals("membre@example.com", resultat.email());
        assertEquals("MEMBRE", resultat.role());
    }

    private Jwt jetonFactice() {
        Instant maintenant = Instant.now();
        return new Jwt(
                "jeton-factice",
                maintenant,
                maintenant.plusSeconds(3600),
                Map.of("alg", "HS256"),
                Map.of("sub", "membre@example.com", "roles", java.util.List.of("MEMBRE"))
        );
    }
}

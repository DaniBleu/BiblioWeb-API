package com.biblioweb.api.service;

import com.biblioweb.api.exception.ConflitMetierException;
import com.biblioweb.api.exception.IdentifiantsInvalidesException;
import com.biblioweb.api.model.ConnexionRequest;
import com.biblioweb.api.model.InscriptionRequest;
import com.biblioweb.api.model.TokenResponse;
import com.biblioweb.api.model.Utilisateur;
import com.biblioweb.api.model.UtilisateurResponse;
import com.biblioweb.api.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
public class AuthService {

    private final UtilisateurRepository repository;
    private final PasswordEncoder encodeur;
    private final JwtEncoder jwtEncoder;
    private final long dureeMinutes;

    public AuthService(
            UtilisateurRepository repository,
            PasswordEncoder encodeur,
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.duree-minutes}") long dureeMinutes
    ) {
        this.repository = repository;
        this.encodeur = encodeur;
        this.jwtEncoder = jwtEncoder;
        this.dureeMinutes = dureeMinutes;
    }

    @Transactional
    public UtilisateurResponse inscrire(InscriptionRequest requete) {
        String email = requete.email().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ConflitMetierException("Un compte existe déjà pour cet email");
        }

        Utilisateur utilisateur = new Utilisateur(
                email,
                encodeur.encode(requete.motDePasse()),
                "MEMBRE"
        );
        return UtilisateurResponse.de(repository.save(utilisateur));
    }

    @Transactional(readOnly = true)
    public TokenResponse connecter(ConnexionRequest requete) {
        Utilisateur utilisateur = repository.findByEmailIgnoreCase(requete.email().trim())
                .filter(compte -> encodeur.matches(requete.motDePasse(), compte.getMotDePasse()))
                .orElseThrow(IdentifiantsInvalidesException::new);

        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("biblioweb")
                .subject(utilisateur.getEmail())
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(dureeMinutes, ChronoUnit.MINUTES))
                .claim("roles", List.of(utilisateur.getRole()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", dureeMinutes * 60);
    }
}

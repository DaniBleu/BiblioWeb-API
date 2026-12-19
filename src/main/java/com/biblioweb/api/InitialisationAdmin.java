package com.biblioweb.api;

import com.biblioweb.api.model.Utilisateur;
import com.biblioweb.api.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

@Configuration
public class InitialisationAdmin {

    @Bean
    CommandLineRunner creerAdministrateur(
            UtilisateurRepository repository,
            PasswordEncoder encodeur,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.motdepasse}") String motDePasse
    ) {
        return args -> {
            String emailNormalise = email.trim().toLowerCase(Locale.ROOT);
            if (!repository.existsByEmailIgnoreCase(emailNormalise)) {
                repository.save(new Utilisateur(
                        emailNormalise,
                        encodeur.encode(motDePasse),
                        "ADMIN"
                ));
            }
        };
    }
}

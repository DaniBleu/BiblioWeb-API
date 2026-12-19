package com.biblioweb.api;

import com.biblioweb.api.model.Livre;
import com.biblioweb.api.model.Membre;
import com.biblioweb.api.repository.LivreRepository;
import com.biblioweb.api.repository.MembreRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class InitialisationDonnees {

    @Bean
    CommandLineRunner chargerDonnees(LivreRepository livres, MembreRepository membres) {
        return args -> {
            if (livres.count() == 0) {
                livres.saveAll(List.of(
                        new Livre("Le Petit Prince", "Antoine de Saint-Exupéry", "Littérature", 1943, true),
                        new Livre("Les Misérables", "Victor Hugo", "Littérature", 1862, false),
                        new Livre("L'Alchimiste", "Paulo Coelho", "Littérature", 1988, true),
                        new Livre("Une si longue lettre", "Mariama Bâ", "Littérature", 1979, true),
                        new Livre("L'Étranger", "Albert Camus", "Littérature", 1942, true),
                        new Livre("Le Rouge et le Noir", "Stendhal", "Littérature", 1830, true),
                        new Livre("Germinal", "Émile Zola", "Littérature", 1885, false),
                        new Livre("Candide", "Voltaire", "Littérature", 1759, true),
                        new Livre("Les Fleurs du mal", "Charles Baudelaire", "Littérature", 1857, true),
                        new Livre("La Peste", "Albert Camus", "Littérature", 1947, true),
                        new Livre("Clean Code", "Robert C. Martin", "Programmation", 2008, true),
                        new Livre("Python pour les débutants", "John Smith", "Programmation", 2022, true),
                        new Livre("Architecture des ordinateurs", "Andrew Tanenbaum", "Informatique", 2013, true)
                ));
            }

            if (membres.count() == 0) {
                membres.saveAll(List.of(
                        new Membre("Jean Dupont", "jean@gmail.com", 2024),
                        new Membre("Marie Martin", "marie@gmail.com", 2025),
                        new Membre("Paul Bernard", "paul@gmail.com", 2026)
                ));
            }
        };
    }
}

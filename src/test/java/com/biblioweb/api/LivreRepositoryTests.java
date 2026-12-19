package com.biblioweb.api;

import com.biblioweb.api.repository.LivreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class LivreRepositoryTests {

    @Autowired
    private LivreRepository repository;

    @Test
    void derivedAndJpqlQueriesReturnMatchingBooks() {
        assertThat(repository.findByAuteur("Victor Hugo"))
                .extracting(livre -> livre.getTitre())
                .contains("Les Misérables");
        assertThat(repository.countByDisponibleTrue()).isGreaterThan(0);
        assertThat(repository.rechercherParMot("petit"))
                .extracting(livre -> livre.getTitre())
                .contains("Le Petit Prince");
    }
}

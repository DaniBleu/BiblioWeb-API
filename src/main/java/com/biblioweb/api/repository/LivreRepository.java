package com.biblioweb.api.repository;

import com.biblioweb.api.model.Livre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LivreRepository extends JpaRepository<Livre, Long>, JpaSpecificationExecutor<Livre> {

    List<Livre> findByTitreContainingIgnoreCase(String titre);

    Page<Livre> findByTitreContainingIgnoreCase(String titre, Pageable pageable);

    List<Livre> findByDisponible(boolean disponible);

    Page<Livre> findByDisponible(boolean disponible, Pageable pageable);

    List<Livre> findByTitreContainingIgnoreCaseAndDisponible(String titre, boolean disponible);

    Page<Livre> findByTitreContainingIgnoreCaseAndDisponible(
            String titre,
            boolean disponible,
            Pageable pageable
    );

    List<Livre> findByAuteur(String auteur);

    List<Livre> findByAnneeGreaterThan(int annee);

    List<Livre> findByDisponibleTrueOrderByTitreAsc();

    long countByDisponibleTrue();

    long countByDisponibleFalse();

    boolean existsByTitreIgnoreCase(String titre);

    boolean existsByTitreIgnoreCaseAndAuteurIgnoreCase(String titre, String auteur);

    boolean existsByTitreIgnoreCaseAndAuteurIgnoreCaseAndIdNot(String titre, String auteur, Long id);

    List<Livre> findTop5ByOrderByAnneeAsc();

    @Query("""
            select l from Livre l
            where lower(l.titre) like lower(concat('%', :mot, '%'))
            order by l.annee desc
            """)
    List<Livre> rechercherParMot(@Param("mot") String mot);

    @Query("select avg(l.annee) from Livre l")
    Double moyenneAnneePublication();

}

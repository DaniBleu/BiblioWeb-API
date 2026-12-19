package com.biblioweb.api.repository;

import com.biblioweb.api.model.Membre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MembreRepository extends JpaRepository<Membre, Long> {

    List<Membre> findByNomContainingIgnoreCase(String nom);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}

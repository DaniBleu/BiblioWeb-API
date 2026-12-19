package com.biblioweb.api.repository;

import com.biblioweb.api.model.Emprunt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    long countByMembre_IdAndDateRetourIsNull(Long membreId);
}

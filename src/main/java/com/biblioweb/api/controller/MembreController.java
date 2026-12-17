package com.biblioweb.api.controller;

import com.biblioweb.api.model.Membre;
import com.biblioweb.api.service.MembreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membres")
public class MembreController {

    private final MembreService service;

    public MembreController(MembreService service) {
        this.service = service;
    }

    @GetMapping
    public List<Membre> lister() {
        return service.trouverTous();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Membre> detail(@PathVariable Long id) {
        return service.trouverParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
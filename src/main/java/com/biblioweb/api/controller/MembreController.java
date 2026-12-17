package com.biblioweb.api.controller;

import com.biblioweb.api.model.Membre;
import com.biblioweb.api.model.MembreRequest;
import com.biblioweb.api.exception.RessourceIntrouvableException;
import com.biblioweb.api.service.MembreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/membres")
@Tag(name = "Membres", description = "Gestion des membres de la bibliothèque")
public class MembreController {

    private final MembreService service;

    public MembreController(MembreService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les membres")
    @ApiResponse(responseCode = "200", description = "Liste des membres")
    public List<Membre> lister() {
        return service.trouverTous();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un membre")
    @ApiResponse(responseCode = "200", description = "Membre trouvé")
    @ApiResponse(responseCode = "404", description = "Membre introuvable")
    public Membre detail(@PathVariable Long id) {
        return service.trouverParId(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Membre", id));
    }

    @PostMapping
    @Operation(summary = "Créer un membre")
    @ApiResponse(responseCode = "201", description = "Membre créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    public ResponseEntity<Membre> creer(@Valid @RequestBody MembreRequest requete) {
        Membre cree = service.creer(requete);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier entièrement un membre")
    @ApiResponse(responseCode = "200", description = "Membre modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Membre introuvable")
    public Membre modifier(
            @PathVariable Long id,
            @Valid @RequestBody MembreRequest requete
    ) {
        return service.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un membre")
    @ApiResponse(responseCode = "204", description = "Membre supprimé")
    @ApiResponse(responseCode = "404", description = "Membre introuvable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
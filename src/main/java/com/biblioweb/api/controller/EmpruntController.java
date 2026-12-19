package com.biblioweb.api.controller;

import com.biblioweb.api.model.EmpruntRequest;
import com.biblioweb.api.model.EmpruntResponse;
import com.biblioweb.api.service.EmpruntService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/emprunts")
@Tag(name = "Emprunts", description = "Gestion des emprunts de livres")
public class EmpruntController {

    private final EmpruntService service;

    public EmpruntController(EmpruntService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les emprunts")
    @ApiResponse(responseCode = "200", description = "Liste des emprunts")
    public List<EmpruntResponse> lister() {
        return service.trouverTous();
    }

    @PostMapping
    @Operation(summary = "Créer un emprunt")
    @ApiResponse(responseCode = "201", description = "Emprunt créé")
    @ApiResponse(responseCode = "400", description = "Identifiants invalides")
    @ApiResponse(responseCode = "404", description = "Livre ou membre introuvable")
    @ApiResponse(responseCode = "409", description = "Livre déjà emprunté")
    public ResponseEntity<EmpruntResponse> creer(@Valid @RequestBody EmpruntRequest requete) {
        EmpruntResponse cree = service.creer(requete);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @PutMapping("/{id}/retour")
    @Operation(summary = "Enregistrer le retour d'un livre")
    @ApiResponse(responseCode = "200", description = "Livre retourné")
    @ApiResponse(responseCode = "404", description = "Emprunt introuvable")
    @ApiResponse(responseCode = "409", description = "Emprunt déjà retourné")
    public EmpruntResponse retourner(@PathVariable Long id) {
        return service.retourner(id);
    }
}

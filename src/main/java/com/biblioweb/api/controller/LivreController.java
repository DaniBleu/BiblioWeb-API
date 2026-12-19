
package com.biblioweb.api.controller;

// Importation du modèle Livre
import com.biblioweb.api.model.LivreResponse;
import com.biblioweb.api.model.PageResponse;
import com.biblioweb.api.model.StatistiquesLivres;
import com.biblioweb.api.model.LivreRequest;
import com.biblioweb.api.service.LivreService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.net.URI;
import java.util.List;

// Indique à Spring que cette classe est un contrôleur REST.
// Les objets retournés seront automatiquement convertis en JSON.
@RestController
@Tag(name = "Livres", description = "Gestion du catalogue de livres")
@RequestMapping("/api/livres")
public class LivreController {

    // Déclaration du service utilisé par le contrôleur.
    // final signifie que cette référence ne sera pas réaffectée.
    private final LivreService service;

    // Constructeur permettant à Spring d'injecter automatiquement
    // une instance de LivreService dans ce contrôleur.
    public LivreController(LivreService service) {
        this.service = service;
    }

    // Associe cette méthode aux requêtes HTTP GET sur /api/livres.
    @GetMapping

    // Retourne une liste de livres au format JSON.
    public PageResponse<LivreResponse> lister(
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size,
            @RequestParam(defaultValue = "titre") String sort,
            @RequestParam(required = false) List<Long> ids
    ) {
        return service.paginer(recherche, titre, categorie, disponible, page, size, sort, ids);
    }

    // Associe cette méthode aux requêtes GET sur /api/livres/{id}.
    // Exemple : /api/livres/5
    @GetMapping("/{id}")

    // ResponseEntity permet de contrôler la réponse HTTP :
    // le contenu retourné et le statut HTTP.
    public LivreResponse detail(@PathVariable Long id) {
        return service.trouverParId(id);
    }

    @GetMapping("/statistiques")
    public StatistiquesLivres statistiques() {
        return service.obtenirStatistiques();
    }

    @PostMapping
    @Operation(summary = "Créer un livre")
    @ApiResponse(responseCode = "201", description = "Livre créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    public ResponseEntity<LivreResponse> creer(@Valid @RequestBody LivreRequest requete) {
        LivreResponse cree = service.creer(requete);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier entièrement un livre")
    public LivreResponse modifier(
            @PathVariable Long id,
            @Valid @RequestBody LivreRequest requete
    ) {
        return service.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un livre")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}

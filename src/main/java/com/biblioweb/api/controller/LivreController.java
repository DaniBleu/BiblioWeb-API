
package com.biblioweb.api.controller;

// Importation du modèle Livre
import com.biblioweb.api.model.Livre;
import com.biblioweb.api.model.StatistiquesLivres;
import com.biblioweb.api.model.LivreRequest;
import com.biblioweb.api.exception.RessourceIntrouvableException;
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

// Autorise les requêtes provenant de ton frontend
// exécuté à cette adresse avec Live Server.
@CrossOrigin(origins = "http://127.0.0.1:5500")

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
    public List<Livre> lister(

        // Récupère le paramètre facultatif "titre" dans l'URL.
        // Exemple : /api/livres?titre=Python
        @RequestParam(required = false) String titre,

        // Récupère le paramètre facultatif "disponible".
        // Exemple : /api/livres?disponible=true
        // Boolean accepte true, false ou null si le paramètre est absent.
        @RequestParam(required = false) Boolean disponible

    ) {
        // Transmet les critères au service.
        // Le contrôleur ne réalise pas lui-même le filtrage.
        return service.filtrer(titre, disponible);
    }

    // Associe cette méthode aux requêtes GET sur /api/livres/{id}.
    // Exemple : /api/livres/5
    @GetMapping("/{id}")

    // ResponseEntity permet de contrôler la réponse HTTP :
    // le contenu retourné et le statut HTTP.
    public Livre detail(@PathVariable Long id) {
        return service.trouverParId(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livre", id));
    }

    @GetMapping("/statistiques")
    public StatistiquesLivres statistiques() {
        return service.obtenirStatistiques();
    }

    @PostMapping
    @Operation(summary = "Créer un livre")
    @ApiResponse(responseCode = "201", description = "Livre créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    public ResponseEntity<Livre> creer(@Valid @RequestBody LivreRequest requete) {
        Livre cree = service.creer(requete);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier entièrement un livre")
    public Livre modifier(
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

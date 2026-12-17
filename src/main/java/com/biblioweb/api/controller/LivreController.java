
package com.biblioweb.api.controller;

// Importation du modèle Livre
import com.biblioweb.api.model.Livre;

import com.biblioweb.api.model.StatistiquesLivres;

// Importation du service qui contient la logique métier
import com.biblioweb.api.service.LivreService;

// Permet de construire et gérer les réponses HTTP
import org.springframework.http.ResponseEntity;

// Importation des annotations Spring pour gérer les requêtes HTTP
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Autorise les requêtes provenant de ton frontend
// exécuté à cette adresse avec Live Server.
@CrossOrigin(origins = "http://127.0.0.1:5500")

// Indique à Spring que cette classe est un contrôleur REST.
// Les objets retournés seront automatiquement convertis en JSON.
@RestController

// Définit le chemin commun à toutes les routes de ce contrôleur.
// Toutes les URL commenceront par /api/livres.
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
    public ResponseEntity<Livre> detail(

        // Récupère l'identifiant présent dans le chemin de l'URL.
        // Exemple : pour /api/livres/5, id vaut 5.
        @PathVariable Long id

    ) {

        // Demande au service de rechercher le livre correspondant à l'ID.
        return service.trouverParId(id)

                // Si le livre existe, retourne une réponse HTTP 200 OK
                // contenant le livre trouvé.
                .map(ResponseEntity::ok)

                // Si aucun livre ne correspond à l'ID,
                // retourne une réponse HTTP 404 Not Found sans contenu.
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/statistiques")
    public StatistiquesLivres statistiques() {
        return service.obtenirStatistiques();
    }
}

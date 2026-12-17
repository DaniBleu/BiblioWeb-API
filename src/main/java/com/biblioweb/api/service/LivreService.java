
package com.biblioweb.api.service;

// Importation du modèle Livre
import com.biblioweb.api.model.Livre;
import com.biblioweb.api.model.StatistiquesLivres;
import com.biblioweb.api.model.LivreRequest;
import com.biblioweb.api.exception.RessourceIntrouvableException;

// Permet à Spring de reconnaître cette classe comme un service
import org.springframework.stereotype.Service;

// Importation des classes nécessaires
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

// Indique à Spring que cette classe appartient à la couche métier (Service)
@Service
public class LivreService {

    private final AtomicLong compteur = new AtomicLong(13);

    // Stockage temporaire des livres en mémoire.
    // ArrayList permet de créer une liste modifiable.
    // List.of() initialise la liste avec les 13 livres.
    private final List<Livre> livres = new ArrayList<>(List.of(

            // Chaque objet Livre contient :
            // id, titre, auteur, catégorie, année de publication, disponibilité.
            new Livre(1L, "Le Petit Prince", "Antoine de Saint-Exupéry", "Littérature", 1943, true),
            new Livre(2L, "Les Misérables", "Victor Hugo", "Littérature", 1862, false),
            new Livre(3L, "L'Alchimiste", "Paulo Coelho", "Littérature", 1988, true),
            new Livre(4L, "Une si longue lettre", "Mariama Bâ", "Littérature", 1979, true),
            new Livre(5L, "L'Étranger", "Albert Camus", "Littérature", 1942, true),
            new Livre(6L, "Le Rouge et le Noir", "Stendhal", "Littérature", 1830, true),
            new Livre(7L, "Germinal", "Émile Zola", "Littérature", 1885, false),
            new Livre(8L, "Candide", "Voltaire", "Littérature", 1759, true),
            new Livre(9L, "Les Fleurs du mal", "Charles Baudelaire", "Littérature", 1857, true),
            new Livre(10L, "La Peste", "Albert Camus", "Littérature", 1947, true),
            new Livre(11L, "Clean Code", "Robert C. Martin", "Programmation", 2008, true),
            new Livre(12L, "Python pour les débutants", "John Smith", "Programmation", 2022, true),
            new Livre(13L, "Architecture des ordinateurs", "Andrew Tanenbaum", "Informatique", 2013, true)
    ));

    // Méthode qui retourne la liste complète des livres.
    // List<Livre> signifie que le résultat est une liste d'objets Livre.
    public List<Livre> trouverTous() {
        return livres;
    }

    // Recherche un livre à partir de son identifiant.
    // Optional<Livre> permet de représenter :
    // - un livre trouvé ;
    // - l'absence de livre correspondant à cet ID.
    public Optional<Livre> trouverParId(Long id) {

        // stream() transforme la liste en flux pour effectuer des opérations.
        return livres.stream()

                // filter() conserve uniquement les livres dont l'ID correspond
                // à celui reçu en paramètre.
                .filter(livre -> livre.id().equals(id))

                // findFirst() retourne le premier résultat trouvé.
                // Il renvoie un Optional vide si aucun livre ne correspond.
                .findFirst();
    }

    // Filtre les livres selon deux critères facultatifs :
    // - titre : recherche partielle dans le titre ;
    // - disponible : recherche selon la disponibilité.
    public List<Livre> filtrer(String titre, Boolean disponible) {

        // Au départ, resultat référence la liste complète des livres.
        List<Livre> resultat = livres;

        // Vérifie si un titre a été fourni et s'il n'est pas vide.
        if (titre != null && !titre.isBlank()) {

            // Transforme la liste actuelle en flux.
            resultat = resultat.stream()

                    // Conserve les livres dont le titre contient le texte recherché.
                    .filter(livre -> livre.titre().toLowerCase(Locale.ROOT)

                            // toLowerCase() rend la comparaison insensible
                            // aux différences entre majuscules et minuscules.
                            // contains() vérifie si le titre contient le texte recherché.
                            .contains(titre.toLowerCase(Locale.ROOT)))

                    // Convertit les résultats du flux en une nouvelle liste.
                    .toList();
        }

        // Vérifie si un critère de disponibilité a été fourni.
        // null signifie qu'aucun filtre de disponibilité n'est demandé.
        if (disponible != null) {

            // Filtre les résultats précédents selon la disponibilité.
            resultat = resultat.stream()

                    // Conserve les livres dont la disponibilité correspond
                    // à la valeur reçue : true ou false.
                    .filter(livre -> livre.disponible() == disponible)

                    // Transforme le flux filtré en liste.
                    .toList();
        }

        // Retourne la liste finale après application des filtres.
        // Si aucun livre ne correspond, la liste retournée est vide.
        return resultat;
    }

    public long compterDisponibles() {
        return livres.stream()
                .filter(Livre::disponible)
                .count();
    }

    public long compterEmpruntes() {
        return livres.stream()
                .filter(livre -> !livre.disponible())
                .count();
    }

    public double calculerAnneeMoyenne() {
        return livres.stream()
                .mapToInt(Livre::annee)
                .average()
                .orElse(0.0);
    }

    public StatistiquesLivres obtenirStatistiques() {
        return new StatistiquesLivres(
                livres.size(),
                (int) compterDisponibles(),
                (int) compterEmpruntes(),
                calculerAnneeMoyenne()
        );
    }

    public Livre creer(LivreRequest requete) {
        String categorie = requete.categorie() == null || requete.categorie().isBlank()
                ? "Non classé" : requete.categorie();
        Livre livre = new Livre(
                compteur.incrementAndGet(),
                requete.titre(),
                requete.auteur(),
                categorie,
                requete.annee(),
                requete.disponible()
        );
        livres.add(livre);
        return livre;
    }

    public Livre modifier(Long id, LivreRequest requete) {
        Livre existant = trouverParId(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livre", id));
        String categorie = requete.categorie() == null || requete.categorie().isBlank()
                ? existant.categorie() : requete.categorie();
        Livre misAJour = new Livre(
                id,
                requete.titre(),
                requete.auteur(),
                categorie,
                requete.annee(),
                requete.disponible()
        );
        livres.set(livres.indexOf(existant), misAJour);
        return misAJour;
    }

    public void supprimer(Long id) {
        Livre existant = trouverParId(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livre", id));
        livres.remove(existant);
    }

    public Livre marquerIndisponible(Long id) {
        Livre existant = trouverParId(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livre", id));
        Livre misAJour = new Livre(
                existant.id(),
                existant.titre(),
                existant.auteur(),
                existant.categorie(),
                existant.annee(),
                false
        );
        livres.set(livres.indexOf(existant), misAJour);
        return misAJour;
    }
}

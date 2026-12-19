package com.biblioweb.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "livres",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_livres_titre_auteur",
                columnNames = {"titre", "auteur"}
        )
)
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false)
    private String auteur;

    @Column(nullable = false)
    private String categorie = "Non classé";

    @Column(nullable = false)
    private int annee;

    @Column(nullable = false)
    private boolean disponible = true;

    protected Livre() {
    }

    public Livre(String titre, String auteur, int annee, boolean disponible) {
        this(titre, auteur, "Non classé", annee, disponible);
    }

    public Livre(String titre, String auteur, String categorie, int annee, boolean disponible) {
        this.titre = titre;
        this.auteur = auteur;
        this.categorie = categorie == null || categorie.isBlank() ? "Non classé" : categorie;
        this.annee = annee;
        this.disponible = disponible;
    }

    public void modifier(String titre, String auteur, String categorie, int annee, boolean disponible) {
        this.titre = titre;
        this.auteur = auteur;
        if (categorie != null && !categorie.isBlank()) {
            this.categorie = categorie;
        }
        this.annee = annee;
        this.disponible = disponible;
    }

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public String getCategorie() {
        return categorie;
    }

    public int getAnnee() {
        return annee;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}

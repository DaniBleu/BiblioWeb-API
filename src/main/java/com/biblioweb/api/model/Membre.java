package com.biblioweb.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "membres")
public class Membre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private int anneeInscription;

    protected Membre() {
    }

    public Membre(String nom, String email, int anneeInscription) {
        this.nom = nom;
        this.email = email;
        this.anneeInscription = anneeInscription;
    }

    public void modifier(String nom, String email, int anneeInscription) {
        this.nom = nom;
        this.email = email;
        this.anneeInscription = anneeInscription;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public int getAnneeInscription() {
        return anneeInscription;
    }
}

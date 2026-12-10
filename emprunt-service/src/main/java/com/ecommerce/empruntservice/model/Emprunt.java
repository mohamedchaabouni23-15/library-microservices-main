package com.ecommerce.empruntservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity   // table "emprunt" dans MySQL
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private int livreId;            // id du livre emprunte (le livre est dans livre-service !)
    private String nomEmprunteur;   // qui a emprunte
    private LocalDate dateEmprunt;  // date de l'emprunt
    private boolean retourne;       // true si le livre a ete rendu

    public Emprunt() { }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getLivreId() { return livreId; }
    public void setLivreId(int livreId) { this.livreId = livreId; }

    public String getNomEmprunteur() { return nomEmprunteur; }
    public void setNomEmprunteur(String nomEmprunteur) { this.nomEmprunteur = nomEmprunteur; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public boolean isRetourne() { return retourne; }
    public void setRetourne(boolean retourne) { this.retourne = retourne; }
}
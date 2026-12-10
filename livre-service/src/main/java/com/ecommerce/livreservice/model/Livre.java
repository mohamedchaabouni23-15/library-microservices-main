package com.ecommerce.livreservice.model;

import org.springframework.data.annotation.Id;                     // @Id de Spring Data (PAS jakarta)
import org.springframework.data.mongodb.core.mapping.Document;     // @Document = document MongoDB

@Document(collection = "livres")   // cette classe = un document dans la collection "livres"
public class Livre {

    @Id                  // devient le champ "_id" dans MongoDB
    private Integer id;  // plus de @GeneratedValue : MongoDB ne fait pas d'auto-increment

    private String titre;
    private String auteur;
    private int nbExemplaires;

    public Livre() { }           // constructeur vide OBLIGATOIRE pour Spring Data (et Jackson)

    public Livre(Integer id, String titre, String auteur, int nbExemplaires) {
        this.id = id;
        this.titre = titre;
        this.auteur = auteur;
        this.nbExemplaires = nbExemplaires;
    }

    // ----- Getters : permettent de LIRE un attribut (Jackson les utilise pour creer le JSON)
    // ----- Setters : permettent de MODIFIER un attribut (Jackson les utilise pour lire le JSON recu)

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public int getNbExemplaires() {
        return nbExemplaires;
    }

    public void setNbExemplaires(int nbExemplaires) {
        this.nbExemplaires = nbExemplaires;
    }
}
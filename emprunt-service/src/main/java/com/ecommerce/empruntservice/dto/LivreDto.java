package com.ecommerce.empruntservice.dto;

// DTO = Data Transfer Object : simple classe (PAS une @Entity) qui a EXACTEMENT
// les memes champs que le JSON renvoye par livre-service :
// {"id":1,"titre":"Le Petit Prince","auteur":"...","nbExemplaires":3}
public class LivreDto {

    private Integer id;
    private String titre;
    private String auteur;
    private int nbExemplaires;

    public LivreDto() { }   // OBLIGATOIRE : Jackson cree l'objet avec, puis appelle les setters

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public int getNbExemplaires() { return nbExemplaires; }
    public void setNbExemplaires(int nbExemplaires) { this.nbExemplaires = nbExemplaires; }
}
package com.ecommerce.empruntservice.dto;

import java.time.LocalDate;

// Ce qu'on renvoie au client : l'emprunt + le livre COMPLET (au lieu du simple livreId)
public class EmpruntResponse {

    private int id;
    private String nomEmprunteur;
    private LocalDate dateEmprunt;
    private boolean retourne;
    private LivreDto livre;   // <- les infos du livre, recuperees via Feign

    public EmpruntResponse() { }

    public EmpruntResponse(int id, String nomEmprunteur, LocalDate dateEmprunt,
                           boolean retourne, LivreDto livre) {
        this.id = id;
        this.nomEmprunteur = nomEmprunteur;
        this.dateEmprunt = dateEmprunt;
        this.retourne = retourne;
        this.livre = livre;
    }

    public int getId() { return id; }
    public String getNomEmprunteur() { return nomEmprunteur; }
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public boolean isRetourne() { return retourne; }
    public LivreDto getLivre() { return livre; }
}
package com.ecommerce.livreservice.web;

import com.ecommerce.livreservice.model.Livre;
import com.ecommerce.livreservice.repository.LivreRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import com.ecommerce.livreservice.exception.*;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
@Tag(name = "Livres", description = "API de gestion des livres")
@RestController            // classe qui repond aux requetes HTTP en JSON
@RequestMapping("/livres") // toutes les URL commencent par /livres
public class LivreController {

    private final LivreRepository livreRepository;

    // injection de dependance : Spring nous donne le repository (pas de "new")
    public LivreController(LivreRepository livreRepository) {
        this.livreRepository = livreRepository;
    }

    // valeurs lues depuis le Config Server (MyConfig)
    @Value("${me}")
    private String me;
    @Value("${global}")
    private String global;

    // GET /livres/info -> prouve que la config vient du Config Server
    @GetMapping("/info")
    public String tellMe() {
        return global + " - Je suis le microservice " + me;
    }

    // GET /livres -> liste de tous les livres
    @Operation(summary = "Recuperer tous les livres",
            description = "Retourne la liste complete des livres")
    @GetMapping
    public List<Livre> listeLivres() {
        return livreRepository.findAll();
    }

    // GET /livres/3 -> un seul livre
    @Operation(summary = "Afficher un livre",
            description = "Retourne un livre par son id, ou 404 s'il n'existe pas")
    @GetMapping("/{id}")
    public Livre afficherUnLivre(@PathVariable int id) {
        return livreRepository.findById(id).orElseThrow(() -> new LivreIntrouvableException("Livre introuvable avec l'id " + id));

    }

    // POST /livres (JSON dans le body) -> ajouter un livre
    @Operation(summary = "Ajouter un livre", description = "Cree un livre avec un id automatique (201)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Livre ajouterLivre(@RequestBody Livre livre) {
        // MongoDB ne genere pas d'id numerique : on prend le plus grand id + 1 (ou 1 si la collection est vide)
        int prochainId = livreRepository.findTopByOrderByIdDesc()
                .map(dernier -> dernier.getId() + 1)
                .orElse(1);
        livre.setId(prochainId);
        return livreRepository.save(livre);
    }

    // PUT /livres/3 -> modifier un livre
    @Operation(summary = "Modifier un livre", description = "Met a jour un livre, ou 404 s'il n'existe pas")
    @PutMapping("/{id}")
    public Livre modifierLivre(@PathVariable int id, @RequestBody Livre livreModifie) {
        Livre livre = afficherUnLivre(id);   // reutilise la methode : lance 404 si absent
        livre.setTitre(livreModifie.getTitre());
        livre.setAuteur(livreModifie.getAuteur());
        livre.setNbExemplaires(livreModifie.getNbExemplaires());
        return livreRepository.save(livre);
    }

    // DELETE /livres/3
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerLivre(@PathVariable int id) {
        if (!livreRepository.existsById(id)) {
            throw new LivreIntrouvableException("Livre introuvable avec l'id " + id);
        }
        livreRepository.deleteById(id);
    }

    // PUT /livres/3/emprunter -> retire 1 exemplaire (utilise plus tard par emprunt-service)
    @PutMapping("/{id}/emprunter")
    public Livre emprunter(@PathVariable int id) {
        Livre livre = afficherUnLivre(id);
        if (livre.getNbExemplaires() <= 0) {
            throw new LivreIndisponibleException("Le livre '" + livre.getTitre() + "' n'est plus disponible");
        }
        livre.setNbExemplaires(livre.getNbExemplaires() - 1);
        return livreRepository.save(livre);
    }

    // PUT /livres/3/retourner -> rend 1 exemplaire
    @PutMapping("/{id}/retourner")
    public Livre retourner(@PathVariable int id) {
        Livre livre = afficherUnLivre(id);
        livre.setNbExemplaires(livre.getNbExemplaires() + 1);
        return livreRepository.save(livre);
    }}
package com.ecommerce.empruntservice.web;

import com.ecommerce.empruntservice.client.LivreClient;
import com.ecommerce.empruntservice.dto.EmpruntResponse;
import com.ecommerce.empruntservice.dto.LivreDto;
import com.ecommerce.empruntservice.exception.EmpruntDejaRetourneException;
import com.ecommerce.empruntservice.exception.EmpruntIntrouvableException;
import com.ecommerce.empruntservice.exception.LivreIndisponibleException;
import com.ecommerce.empruntservice.exception.LivreIntrouvableException;
import com.ecommerce.empruntservice.model.Emprunt;
import com.ecommerce.empruntservice.repository.EmpruntRepository;
import feign.FeignException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Emprunts", description = "API de gestion des emprunts")
@RestController
@RequestMapping("/emprunts")
public class EmpruntController {

    private final EmpruntRepository empruntRepository;   // acces a la base MySQL
    private final LivreClient livreClient;               // client Feign vers livre-service

    // Injection de dependances : Spring fournit le repository ET le client Feign
    public EmpruntController(EmpruntRepository empruntRepository, LivreClient livreClient) {
        this.empruntRepository = empruntRepository;
        this.livreClient = livreClient;
    }

    // Valeurs lues depuis le Config Server (MyConfig)
    @Value("${me}")
    private String me;
    @Value("${global}")
    private String global;

    @Operation(summary = "Info", description = "Prouve que la config vient du Config Server")
    @GetMapping("/info")
    public String tellMe() {
        return global + " - Je suis le microservice " + me;
    }

    @Operation(summary = "Lister les emprunts", description = "Retourne tous les emprunts")
    @GetMapping
    public List<Emprunt> listeEmprunts() {
        return empruntRepository.findAll();
    }

    @Operation(summary = "Afficher un emprunt", description = "404 si l'emprunt n'existe pas")
    @GetMapping("/{id}")
    public Emprunt afficherUnEmprunt(@PathVariable int id) {
        return empruntRepository.findById(id)
                .orElseThrow(() -> new EmpruntIntrouvableException("Emprunt introuvable avec l'id " + id));
    }

    @Operation(summary = "Emprunts d'un livre", description = "Tous les emprunts d'un livre donne")
    @GetMapping("/livre/{livreId}")
    public List<Emprunt> empruntsParLivre(@PathVariable int livreId) {
        return empruntRepository.findByLivreId(livreId);
    }

    @Operation(summary = "Creer un emprunt",
            description = "Verifie via OpenFeign que le livre existe (404) et est disponible (409), puis enregistre")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Emprunt ajouterEmprunt(@RequestBody Emprunt emprunt) {
        // 1) Appel HTTP vers livre-service : verifie le livre et retire 1 exemplaire
        try {
            livreClient.emprunter(emprunt.getLivreId());
        } catch (FeignException.NotFound e) {
            // livre-service a repondu 404 -> le livre n'existe pas
            throw new LivreIntrouvableException("Livre introuvable avec l'id " + emprunt.getLivreId());
        } catch (FeignException.Conflict e) {
            // livre-service a repondu 409 -> plus d'exemplaire
            throw new LivreIndisponibleException("Le livre " + emprunt.getLivreId() + " n'est plus disponible");
        }
        // 2) Le livre est OK -> on enregistre l'emprunt dans MySQL
        emprunt.setDateEmprunt(LocalDate.now());
        emprunt.setRetourne(false);
        return empruntRepository.save(emprunt);
    }

    @Operation(summary = "Details d'un emprunt",
            description = "Retourne l'emprunt avec les informations completes du livre (via OpenFeign)")
    @GetMapping("/{id}/details")
    public EmpruntResponse detailsEmprunt(@PathVariable int id) {
        // 1) L'emprunt depuis MySQL (404 s'il n'existe pas)
        Emprunt emprunt = afficherUnEmprunt(id);
        // 2) Le livre depuis livre-service (appel HTTP via Feign)
        LivreDto livre;
        try {
            livre = livreClient.afficherUnLivre(emprunt.getLivreId());
        } catch (FeignException.NotFound e) {
            throw new LivreIntrouvableException("Livre introuvable avec l'id " + emprunt.getLivreId());
        }
        // 3) On assemble les deux dans une seule reponse
        return new EmpruntResponse(emprunt.getId(), emprunt.getNomEmprunteur(),
                emprunt.getDateEmprunt(), emprunt.isRetourne(), livre);
    }

    @Operation(summary = "Rendre un livre",
            description = "409 si deja retourne ; sinon rend 1 exemplaire au livre via OpenFeign")
    @PutMapping("/{id}/retour")
    public Emprunt retournerEmprunt(@PathVariable int id) {
        Emprunt emprunt = afficherUnEmprunt(id);
        // On ne peut pas rendre deux fois le meme emprunt
        if (emprunt.isRetourne()) {
            throw new EmpruntDejaRetourneException("L'emprunt " + id + " est deja retourne");
        }
        // +1 exemplaire dans livre-service (appel HTTP via Feign)
        livreClient.retourner(emprunt.getLivreId());
        emprunt.setRetourne(true);
        return empruntRepository.save(emprunt);
    }

    @Operation(summary = "Supprimer un emprunt", description = "404 si l'emprunt n'existe pas")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEmprunt(@PathVariable int id) {
        if (!empruntRepository.existsById(id)) {
            throw new EmpruntIntrouvableException("Emprunt introuvable avec l'id " + id);
        }
        empruntRepository.deleteById(id);
    }
}
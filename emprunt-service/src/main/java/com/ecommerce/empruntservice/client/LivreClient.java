package com.ecommerce.empruntservice.client;

import com.ecommerce.empruntservice.dto.LivreDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

// name = "livre-service" : le NOM enregistre dans Eureka (= spring.application.name).
// Feign demande a Eureka l'adresse de ce service -> AUCUNE URL ni port ecrit ici.
@FeignClient(name = "livre-service")
public interface LivreClient {

    // = GET http://<adresse de livre-service>/livres/{id}
    @GetMapping("/livres/{id}")
    LivreDto afficherUnLivre(@PathVariable("id") int id);

    // = PUT http://<adresse de livre-service>/livres/{id}/emprunter
    @PutMapping("/livres/{id}/emprunter")
    LivreDto emprunter(@PathVariable("id") int id);

    // = PUT http://<adresse de livre-service>/livres/{id}/retourner
    @PutMapping("/livres/{id}/retourner")
    LivreDto retourner(@PathVariable("id") int id);
}
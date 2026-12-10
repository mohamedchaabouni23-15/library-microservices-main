package com.ecommerce.livreservice.repository;

import com.ecommerce.livreservice.model.Livre;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

// MongoRepository<Livre, Integer> : meme methodes que JpaRepository (findAll, findById, save, deleteById...)
public interface LivreRepository extends MongoRepository<Livre, Integer> {

    // Spring genere la requete a partir du nom : le livre avec le plus GRAND id
    Optional<Livre> findTopByOrderByIdDesc();
}
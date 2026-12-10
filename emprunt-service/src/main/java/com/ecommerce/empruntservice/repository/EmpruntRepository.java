package com.ecommerce.empruntservice.repository;

import com.ecommerce.empruntservice.model.Emprunt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmpruntRepository extends JpaRepository<Emprunt, Integer> {

    // Spring genere la requete A PARTIR DU NOM de la methode :
    // SELECT * FROM emprunt WHERE livre_id = ?
    List<Emprunt> findByLivreId(int livreId);
}
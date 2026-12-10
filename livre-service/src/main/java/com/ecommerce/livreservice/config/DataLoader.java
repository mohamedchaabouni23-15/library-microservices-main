package com.ecommerce.livreservice.config;

import com.ecommerce.livreservice.model.Livre;
import com.ecommerce.livreservice.repository.LivreRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration   // classe de configuration : Spring lit ses @Bean au demarrage
public class DataLoader {

    // CommandLineRunner = code execute UNE fois, juste apres le demarrage de l'application
    @Bean
    CommandLineRunner chargerLivres(LivreRepository livreRepository) {
        return args -> {
            // on vide la collection pour repartir toujours des memes donnees (comme ddl-auto=create avant)
            livreRepository.deleteAll();
            livreRepository.saveAll(List.of(
                    new Livre(1, "Le Petit Prince", "Antoine de Saint-Exupery", 3),
                    new Livre(2, "Clean Code", "Robert C. Martin", 2),
                    new Livre(3, "Les Miserables", "Victor Hugo", 1),
                    new Livre(4, "L'Etranger", "Albert Camus", 0)   // 0 exemplaire -> pour tester le 409
            ));
            System.out.println(">>> 4 livres charges dans MongoDB");
        };
    }
}
package com.ecommerce.livreservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient   // s'enregistrer dans Eureka (comme dans le TP de la prof)
public class LivreServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(LivreServiceApplication.class, args);
    }
}
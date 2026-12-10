package com.ecommerce.configserver;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication   // = application Spring Boot (config auto + scan des classes)
@EnableConfigServer      // active le serveur de configuration
public class ConfigServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args); // démarre l'application
    }
}
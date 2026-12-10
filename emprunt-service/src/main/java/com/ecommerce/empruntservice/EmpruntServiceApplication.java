package com.ecommerce.empruntservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

// Active les clients Feign : Spring cherche les interfaces annotees FeignClient
@EnableFeignClients
// S'enregistrer dans Eureka (client Eureka)
@EnableDiscoveryClient
@SpringBootApplication
public class EmpruntServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmpruntServiceApplication.class, args);
    }
}
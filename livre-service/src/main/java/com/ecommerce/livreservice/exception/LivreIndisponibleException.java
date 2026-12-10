package com.ecommerce.livreservice.exception;

public class LivreIndisponibleException extends RuntimeException {
    public LivreIndisponibleException(String message) {
        super(message);
    }
}
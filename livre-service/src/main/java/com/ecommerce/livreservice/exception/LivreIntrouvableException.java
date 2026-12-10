package com.ecommerce.livreservice.exception;

// extends RuntimeException = exception "non verifiee" : pas besoin de try/catch partout
public class LivreIntrouvableException extends RuntimeException {
    public LivreIntrouvableException(String message) {
        super(message);   // on transmet le message a la classe parente
    }
}
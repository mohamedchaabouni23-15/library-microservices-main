package com.ecommerce.livreservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice   // surveille TOUS les controllers : attrape leurs exceptions
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // si un controller lance LivreIntrouvableException -> 404 + message
    @ExceptionHandler(LivreIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<String> handleIntrouvable(LivreIntrouvableException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    // si un controller lance LivreIndisponibleException -> 409 + message
    @ExceptionHandler(LivreIndisponibleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<String> handleIndisponible(LivreIndisponibleException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }
}
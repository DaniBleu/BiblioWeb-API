package com.biblioweb.api.exception;

public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String ressource, Long id) {
        super(ressource + " introuvable : " + id);
    }
}

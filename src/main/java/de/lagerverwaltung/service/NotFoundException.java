package de.lagerverwaltung.service;

// id gibt es nicht (404)
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}

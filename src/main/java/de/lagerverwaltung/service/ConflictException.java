package de.lagerverwaltung.service;

// Anfrage ist ok, passt aber nicht zum Stand in der DB (409)
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}

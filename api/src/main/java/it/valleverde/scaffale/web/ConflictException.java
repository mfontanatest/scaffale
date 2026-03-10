package it.valleverde.scaffale.web;

/** Una richiesta che va contro le regole della biblioteca: diventa una risposta 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}

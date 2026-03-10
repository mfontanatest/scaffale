package it.valleverde.scaffale.web;

/** Una risorsa che non esiste: diventa una risposta 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}

package com.parksmart.exception;

/**
 * Thrown when an exit is attempted with a ticket ID that does not exist
 * or has already been processed.
 */
public class InvalidTicketException extends RuntimeException {

    public InvalidTicketException(String ticketId) {
        super("Ticket not found or already processed: " + ticketId);
    }
}

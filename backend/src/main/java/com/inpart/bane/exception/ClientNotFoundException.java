package com.inpart.bane.exception;

/**
 * Exception thrown when a client is not found in the system.
 */
public class ClientNotFoundException extends RuntimeException {
    
    public ClientNotFoundException(Long id) {
        super("Client with ID " + id + " not found");
    }
}


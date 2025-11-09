package com.inpart.bane.exception;

/**
 * Exception thrown when attempting to migrate a client that has already been migrated.
 */
public class ClientAlreadyMigratedException extends RuntimeException {
    
    public ClientAlreadyMigratedException(Long id) {
        super("Client with ID " + id + " has already been migrated");
    }
}


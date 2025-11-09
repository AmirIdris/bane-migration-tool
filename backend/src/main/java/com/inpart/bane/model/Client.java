package com.inpart.bane.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Client entity representing a client in the system.
 * Used for both legacy clients and migrated clients.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    
    /**
     * Unique identifier for the client
     */
    private Long id;
    
    /**
     * Client's full name
     */
    private String name;
    
    /**
     * Client's email address
     */
    private String email;
    
    /**
     * Client's company name
     */
    private String company;
    
    /**
     * Migration status - true if client has been migrated to NewConnect
     */
    private boolean migrated;
    
    /**
     * Timestamp when the client was migrated (null if not migrated)
     */
    private LocalDateTime migratedAt;
}


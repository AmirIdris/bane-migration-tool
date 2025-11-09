package com.inpart.bane.controller;

import com.inpart.bane.model.Client;
import com.inpart.bane.service.ClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for client migration operations.
 * Provides endpoints for viewing legacy clients, migrated clients, and performing migrations.
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class MigrationController {

    private final ClientService clientService;

    /**
     * Get all legacy clients (not yet migrated).
     * 
     * @param search optional search parameter to filter clients
     * @return list of legacy clients
     */
    @GetMapping("/legacy/clients")
    public ResponseEntity<List<Client>> getLegacyClients(
            @RequestParam(required = false) String search) {
        log.info("GET /api/legacy/clients - search: {}", search);
        List<Client> clients = clientService.getLegacyClients(search);
        return ResponseEntity.ok(clients);
    }

    /**
     * Get all migrated clients.
     * 
     * @param search optional search parameter to filter clients
     * @return list of migrated clients
     */
    @GetMapping("/new/clients")
    public ResponseEntity<List<Client>> getMigratedClients(
            @RequestParam(required = false) String search) {
        log.info("GET /api/new/clients - search: {}", search);
        List<Client> clients = clientService.getMigratedClients(search);
        return ResponseEntity.ok(clients);
    }

    /**
     * Migrate a client from legacy system to new system.
     * 
     * @param id the ID of the client to migrate
     * @return the migrated client
     */
    @PostMapping("/migrate/{id}")
    public ResponseEntity<Client> migrateClient(@PathVariable Long id) {
        log.info("POST /api/migrate/{} - Initiating migration", id);
        Client migratedClient = clientService.migrateClient(id);
        log.info("Successfully migrated client {}", id);
        return ResponseEntity.ok(migratedClient);
    }
}


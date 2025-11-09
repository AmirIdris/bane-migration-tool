package com.inpart.bane.service;

import com.inpart.bane.exception.ClientAlreadyMigratedException;
import com.inpart.bane.exception.ClientNotFoundException;
import com.inpart.bane.model.Client;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Service class handling client migration business logic.
 * Maintains in-memory storage of clients and their migration status.
 */
@Slf4j
@Service
public class ClientService {

    private final ConcurrentHashMap<Long, Client> clients = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    /**
     * Initialize the service with sample legacy clients.
     */
    @PostConstruct
    public void init() {
        log.info("Initializing ClientService with sample data...");
        
        // Create sample legacy clients
        List<Client> sampleClients = List.of(
            Client.builder()
                .id(idCounter.getAndIncrement())
                .name("John Smith")
                .email("john.smith@acmecorp.com")
                .company("Acme Corporation")
                .migrated(false)
                .build(),
            Client.builder()
                .id(idCounter.getAndIncrement())
                .name("Sarah Johnson")
                .email("sarah.j@techstart.io")
                .company("TechStart Inc")
                .migrated(false)
                .build(),
            Client.builder()
                .id(idCounter.getAndIncrement())
                .name("Michael Chen")
                .email("m.chen@globalservices.com")
                .company("Global Services Ltd")
                .migrated(false)
                .build(),
            Client.builder()
                .id(idCounter.getAndIncrement())
                .name("Emily Rodriguez")
                .email("emily.r@innovate.co")
                .company("Innovate Solutions")
                .migrated(false)
                .build(),
            Client.builder()
                .id(idCounter.getAndIncrement())
                .name("David Williams")
                .email("d.williams@enterprise.com")
                .company("Enterprise Systems")
                .migrated(false)
                .build(),
            Client.builder()
                .id(idCounter.getAndIncrement())
                .name("Lisa Anderson")
                .email("lisa.a@digitalmedia.net")
                .company("Digital Media Group")
                .migrated(false)
                .build(),
            Client.builder()
                .id(idCounter.getAndIncrement())
                .name("James Brown")
                .email("james.brown@consulting.biz")
                .company("Brown Consulting")
                .migrated(false)
                .build(),
            Client.builder()
                .id(idCounter.getAndIncrement())
                .name("Maria Garcia")
                .email("maria.g@healthcare.org")
                .company("Healthcare Partners")
                .migrated(false)
                .build()
        );

        sampleClients.forEach(client -> clients.put(client.getId(), client));
        log.info("Initialized {} legacy clients", sampleClients.size());
    }

    /**
     * Get all legacy clients (not yet migrated).
     * 
     * @param searchTerm optional search term to filter clients by name, email, or company
     * @return list of non-migrated clients
     */
    public List<Client> getLegacyClients(String searchTerm) {
        log.info("Fetching legacy clients with search term: {}", searchTerm);
        
        return clients.values().stream()
            .filter(client -> !client.isMigrated())
            .filter(client -> searchTerm == null || searchTerm.isEmpty() || 
                matchesSearchTerm(client, searchTerm))
            .collect(Collectors.toList());
    }

    /**
     * Get all migrated clients.
     * 
     * @param searchTerm optional search term to filter clients by name, email, or company
     * @return list of migrated clients
     */
    public List<Client> getMigratedClients(String searchTerm) {
        log.info("Fetching migrated clients with search term: {}", searchTerm);
        
        return clients.values().stream()
            .filter(Client::isMigrated)
            .filter(client -> searchTerm == null || searchTerm.isEmpty() || 
                matchesSearchTerm(client, searchTerm))
            .collect(Collectors.toList());
    }

    /**
     * Migrate a client from legacy system to new system.
     * 
     * @param id the ID of the client to migrate
     * @return the migrated client
     * @throws ClientNotFoundException if client doesn't exist
     * @throws ClientAlreadyMigratedException if client is already migrated
     */
    public Client migrateClient(Long id) {
        log.info("Attempting to migrate client with ID: {}", id);
        
        Client client = clients.get(id);
        
        if (client == null) {
            log.error("Client with ID {} not found", id);
            throw new ClientNotFoundException(id);
        }
        
        if (client.isMigrated()) {
            log.error("Client with ID {} is already migrated", id);
            throw new ClientAlreadyMigratedException(id);
        }
        
        // Perform migration
        client.setMigrated(true);
        client.setMigratedAt(LocalDateTime.now());
        
        log.info("Migrated client {} successfully", id);
        
        return client;
    }

    /**
     * Get a specific client by ID.
     * 
     * @param id the client ID
     * @return the client if found
     */
    public Optional<Client> getClientById(Long id) {
        return Optional.ofNullable(clients.get(id));
    }

    /**
     * Helper method to check if a client matches the search term.
     */
    private boolean matchesSearchTerm(Client client, String searchTerm) {
        String lowerSearchTerm = searchTerm.toLowerCase();
        return client.getName().toLowerCase().contains(lowerSearchTerm) ||
               client.getEmail().toLowerCase().contains(lowerSearchTerm) ||
               client.getCompany().toLowerCase().contains(lowerSearchTerm);
    }
}


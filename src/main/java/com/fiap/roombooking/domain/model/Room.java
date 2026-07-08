package com.fiap.roombooking.domain.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Raiz de agregado do contexto de Gestão de Salas.
 * Mudanças de estado passam por {@link #update}, garantindo os invariantes.
 */
public class Room {

    private final UUID id;
    private String name;
    private String location;
    private int capacity;
    private Set<Resource> resources;

    private Room(UUID id, String name, String location, int capacity, Set<Resource> resources) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        applyDetails(name, location, capacity, resources);
    }

    public static Room create(String name, String location, int capacity, Set<Resource> resources) {
        return new Room(UUID.randomUUID(), name, location, capacity, resources);
    }

    /** Reconstrói uma sala existente a partir da persistência. */
    public static Room restore(UUID id, String name, String location, int capacity, Set<Resource> resources) {
        return new Room(id, name, location, capacity, resources);
    }

    public void update(String name, String location, int capacity, Set<Resource> resources) {
        applyDetails(name, location, capacity, resources);
    }

    private void applyDetails(String name, String location, int capacity, Set<Resource> resources) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da sala não pode ser vazio");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("A localização da sala não pode ser vazia");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("A capacidade da sala deve ser maior que zero");
        }
        this.name = name.trim();
        this.location = location.trim();
        this.capacity = capacity;
        this.resources = resources == null || resources.isEmpty()
                ? EnumSet.noneOf(Resource.class)
                : EnumSet.copyOf(resources);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    public Set<Resource> getResources() {
        return Collections.unmodifiableSet(resources);
    }
}

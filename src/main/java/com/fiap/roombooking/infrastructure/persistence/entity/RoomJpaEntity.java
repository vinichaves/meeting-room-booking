package com.fiap.roombooking.infrastructure.persistence.entity;

import com.fiap.roombooking.domain.model.Resource;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "rooms")
public class RoomJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private int capacity;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "room_resources", joinColumns = @JoinColumn(name = "room_id"))
    @Column(name = "resource")
    @Enumerated(EnumType.STRING)
    private Set<Resource> resources = new HashSet<>();

    protected RoomJpaEntity() {
        // exigido pelo JPA
    }

    public RoomJpaEntity(UUID id, String name, String location, int capacity, Set<Resource> resources) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
        this.resources = new HashSet<>(resources);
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
        return resources;
    }
}

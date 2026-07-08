package com.fiap.roombooking.interfaces.rest.dto;

import com.fiap.roombooking.domain.model.Resource;
import com.fiap.roombooking.domain.model.Room;

import java.util.Set;
import java.util.UUID;

public record RoomResponse(UUID id, String name, String location, int capacity, Set<Resource> resources) {

    public static RoomResponse from(Room room) {
        return new RoomResponse(room.getId(), room.getName(), room.getLocation(),
                room.getCapacity(), room.getResources());
    }
}

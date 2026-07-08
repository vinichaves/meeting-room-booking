package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.repository.RoomRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ListRoomsUseCase {

    private final RoomRepository roomRepository;

    public ListRoomsUseCase(RoomRepository roomRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository);
    }

    public List<Room> execute() {
        return roomRepository.findAll();
    }

    public Room findById(UUID roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("Sala", roomId));
    }
}

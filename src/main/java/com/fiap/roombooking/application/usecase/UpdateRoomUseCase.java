package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.application.command.UpdateRoomCommand;
import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.repository.RoomRepository;

import java.util.Objects;

public class UpdateRoomUseCase {

    private final RoomRepository roomRepository;

    public UpdateRoomUseCase(RoomRepository roomRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository);
    }

    public Room execute(UpdateRoomCommand command) {
        Room room = roomRepository.findById(command.id())
                .orElseThrow(() -> new NotFoundException("Sala", command.id()));

        boolean nameChanged = !room.getName().equalsIgnoreCase(command.name().trim());
        if (nameChanged && roomRepository.existsByName(command.name())) {
            throw new IllegalArgumentException(
                    "Já existe uma sala com o nome '%s'".formatted(command.name()));
        }

        room.update(command.name(), command.location(), command.capacity(), command.resources());
        return roomRepository.save(room);
    }
}

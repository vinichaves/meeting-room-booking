package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.application.command.CreateRoomCommand;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.repository.RoomRepository;

import java.util.Objects;

public class CreateRoomUseCase {

    private final RoomRepository roomRepository;

    public CreateRoomUseCase(RoomRepository roomRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository);
    }

    public Room execute(CreateRoomCommand command) {
        if (roomRepository.existsByName(command.name())) {
            throw new IllegalArgumentException(
                    "Já existe uma sala com o nome '%s'".formatted(command.name()));
        }
        Room room = Room.create(command.name(), command.location(),
                command.capacity(), command.resources());
        return roomRepository.save(room);
    }
}

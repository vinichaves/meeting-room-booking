package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.repository.RoomRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class FindAvailableRoomsUseCase {

    private final RoomRepository roomRepository;

    public FindAvailableRoomsUseCase(RoomRepository roomRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository);
    }

    public List<Room> execute(LocalDateTime start, LocalDateTime end) {
        return roomRepository.findAvailable(new Period(start, end));
    }
}

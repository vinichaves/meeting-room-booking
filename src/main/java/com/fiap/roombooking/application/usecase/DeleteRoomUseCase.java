package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.exception.DeletionNotAllowedException;
import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.RoomRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class DeleteRoomUseCase {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final Clock clock;

    public DeleteRoomUseCase(RoomRepository roomRepository,
                             BookingRepository bookingRepository,
                             Clock clock) {
        this.roomRepository = Objects.requireNonNull(roomRepository);
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    public void execute(UUID roomId) {
        roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("Sala", roomId));

        if (bookingRepository.existsActiveForRoom(roomId, LocalDateTime.now(clock))) {
            throw new DeletionNotAllowedException(
                    "A sala possui reservas confirmadas futuras e não pode ser excluída");
        }
        roomRepository.deleteById(roomId);
    }
}

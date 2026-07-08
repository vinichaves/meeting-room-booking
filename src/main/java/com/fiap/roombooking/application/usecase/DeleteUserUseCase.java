package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.exception.DeletionNotAllowedException;
import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.UserRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class DeleteUserUseCase {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final Clock clock;

    public DeleteUserUseCase(UserRepository userRepository,
                             BookingRepository bookingRepository,
                             Clock clock) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    public void execute(UUID userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário", userId));

        if (bookingRepository.existsActiveForUser(userId, LocalDateTime.now(clock))) {
            throw new DeletionNotAllowedException(
                    "O usuário possui reservas confirmadas futuras e não pode ser excluído");
        }
        userRepository.deleteById(userId);
    }
}

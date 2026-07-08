package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.application.command.UpdateUserCommand;
import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.User;
import com.fiap.roombooking.domain.repository.UserRepository;

import java.util.Objects;

public class UpdateUserUseCase {

    private final UserRepository userRepository;

    public UpdateUserUseCase(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    public User execute(UpdateUserCommand command) {
        User user = userRepository.findById(command.id())
                .orElseThrow(() -> new NotFoundException("Usuário", command.id()));

        userRepository.findByEmail(command.email())
                .filter(other -> !other.getId().equals(user.getId()))
                .ifPresent(other -> {
                    throw new IllegalArgumentException(
                            "Já existe um usuário com o email '%s'".formatted(command.email()));
                });

        user.update(command.name(), command.email(), command.role());
        return userRepository.save(user);
    }
}

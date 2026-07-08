package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.application.command.CreateUserCommand;
import com.fiap.roombooking.domain.model.User;
import com.fiap.roombooking.domain.repository.UserRepository;

import java.util.Objects;

public class CreateUserUseCase {

    private final UserRepository userRepository;

    public CreateUserUseCase(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    public User execute(CreateUserCommand command) {
        userRepository.findByEmail(command.email()).ifPresent(existing -> {
            throw new IllegalArgumentException(
                    "Já existe um usuário com o email '%s'".formatted(command.email()));
        });
        return userRepository.save(
                User.create(command.name(), command.email(), command.role()));
    }
}

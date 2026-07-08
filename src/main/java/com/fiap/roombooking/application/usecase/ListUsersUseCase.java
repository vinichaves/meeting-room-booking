package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.User;
import com.fiap.roombooking.domain.repository.UserRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ListUsersUseCase {

    private final UserRepository userRepository;

    public ListUsersUseCase(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    public List<User> execute() {
        return userRepository.findAll();
    }

    public User findById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário", userId));
    }
}

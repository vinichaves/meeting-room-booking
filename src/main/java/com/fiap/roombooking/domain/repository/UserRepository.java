package com.fiap.roombooking.domain.repository;

import com.fiap.roombooking.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saída (output port) — implementada pela camada de infraestrutura.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    void deleteById(UUID id);
}

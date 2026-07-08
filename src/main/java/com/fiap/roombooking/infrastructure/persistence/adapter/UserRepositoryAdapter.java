package com.fiap.roombooking.infrastructure.persistence.adapter;

import com.fiap.roombooking.domain.model.User;
import com.fiap.roombooking.domain.repository.UserRepository;
import com.fiap.roombooking.infrastructure.persistence.entity.UserJpaEntity;
import com.fiap.roombooking.infrastructure.persistence.springdata.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;

    public UserRepositoryAdapter(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        UserJpaEntity saved = jpaRepository.save(
                new UserJpaEntity(user.getId(), user.getName(), user.getEmail(), user.getRole()));
        return toDomain(saved);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmailIgnoreCase(email).map(this::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    private User toDomain(UserJpaEntity entity) {
        return User.restore(entity.getId(), entity.getName(), entity.getEmail(), entity.getRole());
    }
}

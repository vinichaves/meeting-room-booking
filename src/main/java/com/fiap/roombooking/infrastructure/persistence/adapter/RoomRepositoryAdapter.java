package com.fiap.roombooking.infrastructure.persistence.adapter;

import com.fiap.roombooking.domain.model.BookingStatus;
import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.repository.RoomRepository;
import com.fiap.roombooking.infrastructure.persistence.entity.RoomJpaEntity;
import com.fiap.roombooking.infrastructure.persistence.springdata.RoomJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RoomRepositoryAdapter implements RoomRepository {

    private final RoomJpaRepository jpaRepository;

    public RoomRepositoryAdapter(RoomJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Room save(Room room) {
        RoomJpaEntity saved = jpaRepository.save(toEntity(room));
        return toDomain(saved);
    }

    @Override
    public Optional<Room> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Room> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Room> findAvailable(Period period) {
        return jpaRepository
                .findAvailable(period.start(), period.end(), BookingStatus.CONFIRMED)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsByName(String name) {
        return jpaRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    private RoomJpaEntity toEntity(Room room) {
        return new RoomJpaEntity(room.getId(), room.getName(), room.getLocation(),
                room.getCapacity(), room.getResources());
    }

    private Room toDomain(RoomJpaEntity entity) {
        return Room.restore(entity.getId(), entity.getName(), entity.getLocation(),
                entity.getCapacity(), entity.getResources());
    }
}

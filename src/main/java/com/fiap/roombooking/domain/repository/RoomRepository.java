package com.fiap.roombooking.domain.repository;

import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.model.Room;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saída (output port) — implementada pela camada de infraestrutura.
 */
public interface RoomRepository {

    Room save(Room room);

    Optional<Room> findById(UUID id);

    List<Room> findAll();

    /** Salas sem nenhuma reserva confirmada sobreposta ao período informado. */
    List<Room> findAvailable(Period period);

    boolean existsByName(String name);

    void deleteById(UUID id);
}

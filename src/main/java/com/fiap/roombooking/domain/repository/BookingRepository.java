package com.fiap.roombooking.domain.repository;

import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.model.Period;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Porta de saída (output port) — implementada pela camada de infraestrutura.
 */
public interface BookingRepository {

    Booking save(Booking booking);

    Optional<Booking> findById(UUID id);

    List<Booking> findAll();

    List<Booking> findByUserId(UUID userId);

    /**
     * Verifica se alguma reserva confirmada da sala se sobrepõe ao período.
     *
     * @param excludeBookingId reserva a ignorar (usado no reagendamento), pode ser null
     */
    boolean existsOverlapping(UUID roomId, Period period, UUID excludeBookingId);

    /**
     * Reservas confirmadas que começam dentro da janela e ainda não foram lembradas.
     */
    List<Booking> findPendingReminders(LocalDateTime windowStart, LocalDateTime windowEnd);

    /** Existe alguma reserva confirmada da sala terminando depois do momento informado? */
    boolean existsActiveForRoom(UUID roomId, LocalDateTime from);

    /** Existe alguma reserva confirmada do usuário terminando depois do momento informado? */
    boolean existsActiveForUser(UUID userId, LocalDateTime from);
}

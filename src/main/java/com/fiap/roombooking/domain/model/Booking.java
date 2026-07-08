package com.fiap.roombooking.domain.model;

import com.fiap.roombooking.domain.exception.InvalidBookingOperationException;
import com.fiap.roombooking.domain.exception.InvalidPeriodException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Raiz de agregado do contexto de Gestão de Reservas (core domain).
 * Todas as transições de estado passam por métodos de comportamento
 * que protegem os invariantes.
 */
public class Booking {

    private final UUID id;
    private final UUID roomId;
    private final UUID userId;
    private Period period;
    private BookingStatus status;
    private boolean reminderSent;
    private final LocalDateTime createdAt;

    private Booking(UUID id, UUID roomId, UUID userId, Period period,
                    BookingStatus status, boolean reminderSent, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.roomId = Objects.requireNonNull(roomId, "roomId must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.period = Objects.requireNonNull(period, "period must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.reminderSent = reminderSent;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static Booking create(UUID roomId, UUID userId, Period period, Clock clock) {
        requireFuture(period, clock);
        return new Booking(UUID.randomUUID(), roomId, userId, period,
                BookingStatus.CONFIRMED, false, LocalDateTime.now(clock));
    }

    /** Reconstrói uma reserva existente a partir da persistência. */
    public static Booking restore(UUID id, UUID roomId, UUID userId, Period period,
                                  BookingStatus status, boolean reminderSent,
                                  LocalDateTime createdAt) {
        return new Booking(id, roomId, userId, period, status, reminderSent, createdAt);
    }

    public void cancel() {
        if (status == BookingStatus.CANCELLED) {
            throw new InvalidBookingOperationException("A reserva já está cancelada");
        }
        this.status = BookingStatus.CANCELLED;
    }

    public void reschedule(Period newPeriod, Clock clock) {
        if (status == BookingStatus.CANCELLED) {
            throw new InvalidBookingOperationException("Uma reserva cancelada não pode ser reagendada");
        }
        requireFuture(newPeriod, clock);
        this.period = Objects.requireNonNull(newPeriod, "newPeriod must not be null");
        this.reminderSent = false; // o novo horário merece um novo lembrete
    }

    public void markReminderSent() {
        if (status == BookingStatus.CANCELLED) {
            throw new InvalidBookingOperationException(
                    "Uma reserva cancelada não pode receber lembretes");
        }
        this.reminderSent = true;
    }

    public boolean isActive() {
        return status == BookingStatus.CONFIRMED;
    }

    private static void requireFuture(Period period, Clock clock) {
        if (period.start().isBefore(LocalDateTime.now(clock))) {
            throw new InvalidPeriodException("A reserva deve ser agendada no futuro");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public UUID getUserId() {
        return userId;
    }

    public Period getPeriod() {
        return period;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public boolean isReminderSent() {
        return reminderSent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

package com.fiap.roombooking.domain.model;

import com.fiap.roombooking.domain.exception.InvalidBookingOperationException;
import com.fiap.roombooking.domain.exception.InvalidPeriodException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-07-01T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.now(FIXED_CLOCK);

    private Booking futureBooking() {
        return Booking.create(UUID.randomUUID(), UUID.randomUUID(),
                new Period(NOW.plusDays(1), NOW.plusDays(1).plusHours(1)), FIXED_CLOCK);
    }

    @Test
    @DisplayName("deve criar uma reserva confirmada no futuro")
    void shouldCreateConfirmedBooking() {
        Booking booking = futureBooking();

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(booking.isActive()).isTrue();
        assertThat(booking.getId()).isNotNull();
    }

    @Test
    @DisplayName("deve rejeitar reserva no passado")
    void shouldRejectPastBooking() {
        Period past = new Period(NOW.minusHours(2), NOW.minusHours(1));

        assertThatThrownBy(() ->
                Booking.create(UUID.randomUUID(), UUID.randomUUID(), past, FIXED_CLOCK))
                .isInstanceOf(InvalidPeriodException.class);
    }

    @Test
    @DisplayName("deve cancelar uma reserva confirmada")
    void shouldCancelBooking() {
        Booking booking = futureBooking();

        booking.cancel();

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(booking.isActive()).isFalse();
    }

    @Test
    @DisplayName("não deve cancelar uma reserva duas vezes")
    void shouldNotCancelTwice() {
        Booking booking = futureBooking();
        booking.cancel();

        assertThatThrownBy(booking::cancel)
                .isInstanceOf(InvalidBookingOperationException.class);
    }

    @Test
    @DisplayName("deve reagendar uma reserva confirmada")
    void shouldReschedule() {
        Booking booking = futureBooking();
        Period newPeriod = new Period(NOW.plusDays(2), NOW.plusDays(2).plusHours(2));

        booking.reschedule(newPeriod, FIXED_CLOCK);

        assertThat(booking.getPeriod()).isEqualTo(newPeriod);
    }

    @Test
    @DisplayName("não deve reagendar uma reserva cancelada")
    void shouldNotRescheduleCancelled() {
        Booking booking = futureBooking();
        booking.cancel();

        assertThatThrownBy(() -> booking.reschedule(
                new Period(NOW.plusDays(3), NOW.plusDays(3).plusHours(1)), FIXED_CLOCK))
                .isInstanceOf(InvalidBookingOperationException.class);
    }
}

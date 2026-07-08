package com.fiap.roombooking.domain.service;

import com.fiap.roombooking.domain.exception.BookingConflictException;
import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.repository.BookingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    private final UUID roomId = UUID.randomUUID();
    private final Period period = new Period(
            LocalDateTime.of(2026, 7, 10, 10, 0),
            LocalDateTime.of(2026, 7, 10, 11, 0));

    @Test
    @DisplayName("sala está disponível quando não há reserva sobreposta")
    void shouldBeAvailable() {
        when(bookingRepository.existsOverlapping(eq(roomId), any(), any())).thenReturn(false);
        AvailabilityService service = new AvailabilityService(bookingRepository);

        assertThat(service.isAvailable(roomId, period, null)).isTrue();
        assertThatCode(() -> service.ensureAvailable(roomId, period, null))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("ensureAvailable lança BookingConflictException em caso de sobreposição")
    void shouldThrowOnConflict() {
        when(bookingRepository.existsOverlapping(eq(roomId), any(), any())).thenReturn(true);
        AvailabilityService service = new AvailabilityService(bookingRepository);

        assertThatThrownBy(() -> service.ensureAvailable(roomId, period, null))
                .isInstanceOf(BookingConflictException.class);
    }
}

package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.model.BookingStatus;
import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.model.Resource;
import com.fiap.roombooking.domain.model.Role;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.model.User;
import com.fiap.roombooking.domain.notification.NotificationGateway;
import com.fiap.roombooking.domain.notification.NotificationMessage;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.RoomRepository;
import com.fiap.roombooking.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendBookingRemindersUseCaseTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-07-01T12:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.now(FIXED_CLOCK);

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationGateway notificationGateway;

    private SendBookingRemindersUseCase useCase;

    private final Room room = Room.restore(UUID.randomUUID(), "War Room", "2nd floor", 10,
            EnumSet.of(Resource.PROJECTOR));
    private final User user = User.restore(UUID.randomUUID(), "Vinicius",
            "vinicius@company.com", Role.USER);

    @BeforeEach
    void setUp() {
        useCase = new SendBookingRemindersUseCase(bookingRepository, roomRepository,
                userRepository, notificationGateway, FIXED_CLOCK, 30);
    }

    @Test
    @DisplayName("deve lembrar reserva próxima uma única vez e marcá-la como lembrada")
    void shouldSendReminderAndMarkSent() {
        Booking booking = Booking.restore(UUID.randomUUID(), room.getId(), user.getId(),
                new Period(NOW.plusMinutes(15), NOW.plusMinutes(75)),
                BookingStatus.CONFIRMED, false, NOW.minusDays(1));

        when(bookingRepository.findPendingReminders(NOW, NOW.plusMinutes(30)))
                .thenReturn(List.of(booking));
        when(roomRepository.findById(room.getId())).thenReturn(Optional.of(room));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        int sent = useCase.execute();

        assertThat(sent).isEqualTo(1);
        assertThat(booking.isReminderSent()).isTrue();

        ArgumentCaptor<NotificationMessage> captor =
                ArgumentCaptor.forClass(NotificationMessage.class);
        verify(notificationGateway).send(captor.capture());
        assertThat(captor.getValue().recipientEmail()).isEqualTo(user.getEmail());
        assertThat(captor.getValue().subject()).isEqualTo("Lembrete de reserva");
        verify(bookingRepository).save(booking);
    }

    @Test
    @DisplayName("não deve fazer nada quando não há reserva próxima")
    void shouldDoNothingWhenNoPendingReminders() {
        when(bookingRepository.findPendingReminders(NOW, NOW.plusMinutes(30)))
                .thenReturn(List.of());

        int sent = useCase.execute();

        assertThat(sent).isZero();
        verify(notificationGateway, never()).send(any());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("reagendar zera a flag de lembrete")
    void rescheduleResetsReminderFlag() {
        Booking booking = Booking.restore(UUID.randomUUID(), room.getId(), user.getId(),
                new Period(NOW.plusMinutes(15), NOW.plusMinutes(75)),
                BookingStatus.CONFIRMED, true, NOW.minusDays(1));

        booking.reschedule(new Period(NOW.plusDays(1), NOW.plusDays(1).plusHours(1)), FIXED_CLOCK);

        assertThat(booking.isReminderSent()).isFalse();
    }
}

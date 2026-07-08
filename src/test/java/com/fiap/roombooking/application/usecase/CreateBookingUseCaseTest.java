package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.application.command.CreateBookingCommand;
import com.fiap.roombooking.domain.exception.BookingConflictException;
import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.model.BookingStatus;
import com.fiap.roombooking.domain.model.Resource;
import com.fiap.roombooking.domain.model.Role;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.model.User;
import com.fiap.roombooking.domain.notification.NotificationGateway;
import com.fiap.roombooking.domain.notification.NotificationMessage;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.RoomRepository;
import com.fiap.roombooking.domain.repository.UserRepository;
import com.fiap.roombooking.domain.service.AvailabilityService;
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
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateBookingUseCaseTest {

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

    private CreateBookingUseCase useCase;

    private final Room room = Room.restore(UUID.randomUUID(), "War Room", "2nd floor", 10,
            EnumSet.of(Resource.PROJECTOR));
    private final User user = User.restore(UUID.randomUUID(), "Vinicius",
            "vinicius@company.com", Role.USER);

    @BeforeEach
    void setUp() {
        useCase = new CreateBookingUseCase(bookingRepository, roomRepository, userRepository,
                new AvailabilityService(bookingRepository), notificationGateway, FIXED_CLOCK);
    }

    private CreateBookingCommand validCommand() {
        return new CreateBookingCommand(room.getId(), user.getId(),
                NOW.plusDays(1), NOW.plusDays(1).plusHours(1));
    }

    @Test
    @DisplayName("deve criar a reserva e notificar o usuário")
    void shouldCreateBookingAndNotify() {
        when(roomRepository.findById(room.getId())).thenReturn(Optional.of(room));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(bookingRepository.existsOverlapping(eq(room.getId()), any(), any())).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking booking = useCase.execute(validCommand());

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(booking.getRoomId()).isEqualTo(room.getId());

        ArgumentCaptor<NotificationMessage> captor =
                ArgumentCaptor.forClass(NotificationMessage.class);
        verify(notificationGateway).send(captor.capture());
        assertThat(captor.getValue().recipientEmail()).isEqualTo(user.getEmail());
    }

    @Test
    @DisplayName("deve rejeitar a reserva quando a sala está ocupada")
    void shouldRejectWhenRoomOccupied() {
        when(roomRepository.findById(room.getId())).thenReturn(Optional.of(room));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(bookingRepository.existsOverlapping(eq(room.getId()), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute(validCommand()))
                .isInstanceOf(BookingConflictException.class);

        verify(bookingRepository, never()).save(any());
        verify(notificationGateway, never()).send(any());
    }

    @Test
    @DisplayName("deve falhar quando a sala não existe")
    void shouldFailWhenRoomNotFound() {
        when(roomRepository.findById(room.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(validCommand()))
                .isInstanceOf(NotFoundException.class);
    }
}

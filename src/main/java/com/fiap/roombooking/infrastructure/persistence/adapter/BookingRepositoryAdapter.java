package com.fiap.roombooking.infrastructure.persistence.adapter;

import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.model.BookingStatus;
import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.infrastructure.persistence.entity.BookingJpaEntity;
import com.fiap.roombooking.infrastructure.persistence.springdata.BookingJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class BookingRepositoryAdapter implements BookingRepository {

    private final BookingJpaRepository jpaRepository;

    public BookingRepositoryAdapter(BookingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Booking save(Booking booking) {
        BookingJpaEntity saved = jpaRepository.save(toEntity(booking));
        return toDomain(saved);
    }

    @Override
    public Optional<Booking> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Booking> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Booking> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsOverlapping(UUID roomId, Period period, UUID excludeBookingId) {
        if (excludeBookingId == null) {
            return jpaRepository.existsOverlapping(
                    roomId, period.start(), period.end(), BookingStatus.CONFIRMED);
        }
        return jpaRepository.existsOverlappingExcluding(
                roomId, period.start(), period.end(), BookingStatus.CONFIRMED, excludeBookingId);
    }

    @Override
    public List<Booking> findPendingReminders(LocalDateTime windowStart, LocalDateTime windowEnd) {
        return jpaRepository
                .findPendingReminders(windowStart, windowEnd, BookingStatus.CONFIRMED)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsActiveForRoom(UUID roomId, LocalDateTime from) {
        return jpaRepository.existsByRoomIdAndStatusAndEndTimeAfter(
                roomId, BookingStatus.CONFIRMED, from);
    }

    @Override
    public boolean existsActiveForUser(UUID userId, LocalDateTime from) {
        return jpaRepository.existsByUserIdAndStatusAndEndTimeAfter(
                userId, BookingStatus.CONFIRMED, from);
    }

    private BookingJpaEntity toEntity(Booking booking) {
        return new BookingJpaEntity(booking.getId(), booking.getRoomId(), booking.getUserId(),
                booking.getPeriod().start(), booking.getPeriod().end(),
                booking.getStatus(), booking.isReminderSent(), booking.getCreatedAt());
    }

    private Booking toDomain(BookingJpaEntity entity) {
        return Booking.restore(entity.getId(), entity.getRoomId(), entity.getUserId(),
                new Period(entity.getStartTime(), entity.getEndTime()),
                entity.getStatus(), entity.isReminderSent(), entity.getCreatedAt());
    }
}

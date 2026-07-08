package com.fiap.roombooking.infrastructure.persistence.springdata;

import com.fiap.roombooking.domain.model.BookingStatus;
import com.fiap.roombooking.infrastructure.persistence.entity.BookingJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface BookingJpaRepository extends JpaRepository<BookingJpaEntity, UUID> {

    List<BookingJpaEntity> findByUserId(UUID userId);

    @Query("""
            select count(b) > 0 from BookingJpaEntity b
            where b.roomId = :roomId
              and b.status = :status
              and b.startTime < :end
              and b.endTime > :start
            """)
    boolean existsOverlapping(@Param("roomId") UUID roomId,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end,
                              @Param("status") BookingStatus status);

    @Query("""
            select count(b) > 0 from BookingJpaEntity b
            where b.roomId = :roomId
              and b.status = :status
              and b.startTime < :end
              and b.endTime > :start
              and b.id <> :excludeId
            """)
    boolean existsOverlappingExcluding(@Param("roomId") UUID roomId,
                                       @Param("start") LocalDateTime start,
                                       @Param("end") LocalDateTime end,
                                       @Param("status") BookingStatus status,
                                       @Param("excludeId") UUID excludeId);

    @Query("""
            select b from BookingJpaEntity b
            where b.status = :status
              and b.reminderSent = false
              and b.startTime between :from and :to
            """)
    List<BookingJpaEntity> findPendingReminders(@Param("from") LocalDateTime from,
                                                @Param("to") LocalDateTime to,
                                                @Param("status") BookingStatus status);

    boolean existsByRoomIdAndStatusAndEndTimeAfter(UUID roomId, BookingStatus status,
                                                   LocalDateTime from);

    boolean existsByUserIdAndStatusAndEndTimeAfter(UUID userId, BookingStatus status,
                                                   LocalDateTime from);
}

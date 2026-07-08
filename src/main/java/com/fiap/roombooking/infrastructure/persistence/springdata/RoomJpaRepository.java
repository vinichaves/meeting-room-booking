package com.fiap.roombooking.infrastructure.persistence.springdata;

import com.fiap.roombooking.domain.model.BookingStatus;
import com.fiap.roombooking.infrastructure.persistence.entity.RoomJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface RoomJpaRepository extends JpaRepository<RoomJpaEntity, UUID> {

    boolean existsByNameIgnoreCase(String name);

    @Query("""
            select r from RoomJpaEntity r
            where not exists (
                select b from BookingJpaEntity b
                where b.roomId = r.id
                  and b.status = :status
                  and b.startTime < :end
                  and b.endTime > :start
            )
            """)
    List<RoomJpaEntity> findAvailable(@Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end,
                                      @Param("status") BookingStatus status);
}

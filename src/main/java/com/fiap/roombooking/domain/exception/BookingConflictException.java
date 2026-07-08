package com.fiap.roombooking.domain.exception;

import java.util.UUID;

public class BookingConflictException extends DomainException {

    public BookingConflictException(UUID roomId) {
        super("A sala %s já está reservada no período solicitado".formatted(roomId));
    }
}

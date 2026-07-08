package com.fiap.roombooking.domain.exception;

import java.util.UUID;

public class NotFoundException extends DomainException {

    public NotFoundException(String resource, UUID id) {
        super("%s com id %s não existe".formatted(resource, id));
    }
}

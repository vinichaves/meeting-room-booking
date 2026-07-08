package com.fiap.roombooking.domain.exception;

public class DeletionNotAllowedException extends DomainException {

    public DeletionNotAllowedException(String message) {
        super(message);
    }
}

package com.cazka.card.card.domain.exception;

public class InvalidPaginationException extends CardServiceException {

    public InvalidPaginationException(String message) {
        super("ERR_INVALID_PAGINATION", 400, message);
    }
}

package com.cazka.card.card.domain.exception;

public abstract class CardServiceException extends RuntimeException {

    private final String errorCode;
    private final int httpStatus;

    protected CardServiceException(String errorCode, int httpStatus, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}

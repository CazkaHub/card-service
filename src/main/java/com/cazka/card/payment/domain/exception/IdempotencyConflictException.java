package com.cazka.card.payment.domain.exception;

import com.cazka.card.card.domain.exception.CardServiceException;

public class IdempotencyConflictException extends CardServiceException {

    public IdempotencyConflictException() {
        super(
                "ERR_IDEMPOTENCY_CONFLICT",
                409,
                "Idempotency key sudah digunakan dengan payload transaksi yang berbeda");
    }
}

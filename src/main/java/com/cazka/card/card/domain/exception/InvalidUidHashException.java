package com.cazka.card.card.domain.exception;

public class InvalidUidHashException extends CardServiceException {

    public InvalidUidHashException() {
        super(
                "ERR_INVALID_UID_HASH",
                400,
                "uidHash harus berupa string hexadecimal SHA-256 sepanjang 64 karakter");
    }
}

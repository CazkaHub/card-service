package com.cazka.card.card.domain.exception;

public class CardAlreadyExistsException extends CardServiceException {

    public CardAlreadyExistsException() {
        super("ERR_CARD_ALREADY_EXISTS", 409, "Kartu dengan UID hash tersebut sudah terdaftar");
    }
}

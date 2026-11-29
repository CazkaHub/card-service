package com.cazka.card.card.domain.exception;

public class CardNotFoundException extends CardServiceException {

    public CardNotFoundException() {
        super("ERR_CARD_NOT_FOUND", 404, "Kartu tidak ditemukan");
    }
}

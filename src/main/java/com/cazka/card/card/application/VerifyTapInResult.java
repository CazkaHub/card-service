package com.cazka.card.card.application;

import java.util.UUID;

public class VerifyTapInResult {

    private final boolean valid;
    private final UUID cardId;
    private final Long currentBalance;
    private final String rejectionCode;
    private final String message;

    private VerifyTapInResult(
            boolean valid, UUID cardId, Long currentBalance, String rejectionCode, String message) {
        this.valid = valid;
        this.cardId = cardId;
        this.currentBalance = currentBalance;
        this.rejectionCode = rejectionCode;
        this.message = message;
    }

    public static VerifyTapInResult valid(UUID cardId, long currentBalance) {
        return new VerifyTapInResult(true, cardId, currentBalance, null, null);
    }

    public static VerifyTapInResult rejected(
            UUID cardId, Long currentBalance, String rejectionCode, String message) {
        return new VerifyTapInResult(false, cardId, currentBalance, rejectionCode, message);
    }

    public boolean isValid() {
        return valid;
    }

    public UUID getCardId() {
        return cardId;
    }

    public Long getCurrentBalance() {
        return currentBalance;
    }

    public String getRejectionCode() {
        return rejectionCode;
    }

    public String getMessage() {
        return message;
    }
}

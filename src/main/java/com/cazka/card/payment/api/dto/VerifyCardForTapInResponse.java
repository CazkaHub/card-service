package com.cazka.card.payment.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public class VerifyCardForTapInResponse {

    private final boolean isValid;
    private final UUID cardId;
    private final Long currentBalance;
    private final String rejectionCode;
    private final String message;

    public VerifyCardForTapInResponse(
            boolean isValid,
            UUID cardId,
            Long currentBalance,
            String rejectionCode,
            String message) {
        this.isValid = isValid;
        this.cardId = cardId;
        this.currentBalance = currentBalance;
        this.rejectionCode = rejectionCode;
        this.message = message;
    }

    @JsonProperty("isValid")
    public boolean isValid() {
        return isValid;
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

package com.cazka.card.payment.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public class ChargeCardRequest {

    @NotNull(message = "cardId wajib diisi")
    private UUID cardId;

    @NotNull(message = "sessionId wajib diisi")
    private UUID sessionId;

    @NotNull(message = "amount wajib diisi")
    @Min(value = 0, message = "amount tidak boleh negatif")
    private Long amount;

    @NotBlank(message = "idempotencyKey wajib diisi")
    @Size(max = 100, message = "idempotencyKey maksimal 100 karakter")
    private String idempotencyKey;

    public ChargeCardRequest() {}

    public UUID getCardId() {
        return cardId;
    }

    public void setCardId(UUID cardId) {
        this.cardId = cardId;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public void setSessionId(UUID sessionId) {
        this.sessionId = sessionId;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }
}

package com.cazka.card.payment.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChargeCardResponse {

    private final boolean paymentSuccess;
    private final Boolean isIdempotentReplay;
    private final UUID transactionId;
    private final long balanceBefore;
    private final long balanceAfter;
    private final Long requiredAmount;
    private final Long shortfallAmount;
    private final String failureCode;
    private final String message;

    public ChargeCardResponse(
            boolean paymentSuccess,
            Boolean isIdempotentReplay,
            UUID transactionId,
            long balanceBefore,
            long balanceAfter,
            Long requiredAmount,
            Long shortfallAmount,
            String failureCode,
            String message) {
        this.paymentSuccess = paymentSuccess;
        this.isIdempotentReplay = isIdempotentReplay;
        this.transactionId = transactionId;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.requiredAmount = requiredAmount;
        this.shortfallAmount = shortfallAmount;
        this.failureCode = failureCode;
        this.message = message;
    }

    public boolean isPaymentSuccess() {
        return paymentSuccess;
    }

    @JsonProperty("isIdempotentReplay")
    public Boolean getIdempotentReplay() {
        return isIdempotentReplay;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public long getBalanceBefore() {
        return balanceBefore;
    }

    public long getBalanceAfter() {
        return balanceAfter;
    }

    public Long getRequiredAmount() {
        return requiredAmount;
    }

    public Long getShortfallAmount() {
        return shortfallAmount;
    }

    public String getFailureCode() {
        return failureCode;
    }

    public String getMessage() {
        return message;
    }
}

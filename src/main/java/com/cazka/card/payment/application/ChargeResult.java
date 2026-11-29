package com.cazka.card.payment.application;

import java.util.UUID;

public class ChargeResult {

    private final boolean paymentSuccess;
    private final boolean idempotentReplay;
    private final UUID transactionId;
    private final long balanceBefore;
    private final long balanceAfter;
    private final Long requiredAmount;
    private final Long shortfallAmount;
    private final String failureCode;
    private final String message;

    private ChargeResult(
            boolean paymentSuccess,
            boolean idempotentReplay,
            UUID transactionId,
            long balanceBefore,
            long balanceAfter,
            Long requiredAmount,
            Long shortfallAmount,
            String failureCode,
            String message) {
        this.paymentSuccess = paymentSuccess;
        this.idempotentReplay = idempotentReplay;
        this.transactionId = transactionId;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.requiredAmount = requiredAmount;
        this.shortfallAmount = shortfallAmount;
        this.failureCode = failureCode;
        this.message = message;
    }

    public static ChargeResult success(UUID transactionId, long balanceBefore, long balanceAfter) {
        return new ChargeResult(
                true, false, transactionId, balanceBefore, balanceAfter, null, null, null, null);
    }

    public static ChargeResult insufficientBalance(
            UUID transactionId, long balance, long requiredAmount) {
        return new ChargeResult(
                false,
                false,
                transactionId,
                balance,
                balance,
                requiredAmount,
                requiredAmount - balance,
                "REJECTED_LOW_BALANCE",
                "Saldo tidak mencukupi untuk menyelesaikan pembayaran.");
    }

    public static ChargeResult cardBlocked(long balance, long requiredAmount) {
        return new ChargeResult(
                false,
                false,
                null,
                balance,
                balance,
                requiredAmount,
                null,
                "REJECTED_CARD_BLOCKED",
                "Kartu diblokir dan tidak dapat digunakan untuk pembayaran.");
    }

    public static ChargeResult idempotentReplay(
            boolean paymentSuccess,
            UUID transactionId,
            long balanceBefore,
            long balanceAfter,
            Long requiredAmount,
            Long shortfallAmount,
            String failureCode) {
        return new ChargeResult(
                paymentSuccess,
                true,
                transactionId,
                balanceBefore,
                balanceAfter,
                requiredAmount,
                shortfallAmount,
                failureCode,
                "Transaksi sudah pernah diproses sebelumnya, mengembalikan hasil sebelumnya.");
    }

    public boolean isPaymentSuccess() {
        return paymentSuccess;
    }

    public boolean isIdempotentReplay() {
        return idempotentReplay;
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

package com.cazka.card.payment.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class WalletTransaction {

    private final UUID id;
    private final UUID cardId;
    private final UUID sessionId;
    private final WalletTrxType type;
    private final long amountRp;
    private final long balanceBeforeRp;
    private final long balanceAfterRp;
    private final WalletTrxStatus status;
    private final String idempotencyKey;
    private final Instant createdAt;

    public WalletTransaction(
            UUID id,
            UUID cardId,
            UUID sessionId,
            WalletTrxType type,
            long amountRp,
            long balanceBeforeRp,
            long balanceAfterRp,
            WalletTrxStatus status,
            String idempotencyKey,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.cardId = Objects.requireNonNull(cardId, "cardId must not be null");
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        if (amountRp < 0 || balanceBeforeRp < 0 || balanceAfterRp < 0) {
            throw new IllegalArgumentException("Wallet monetary values must not be negative");
        }
        this.amountRp = amountRp;
        this.balanceBeforeRp = balanceBeforeRp;
        this.balanceAfterRp = balanceAfterRp;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.idempotencyKey =
                Objects.requireNonNull(idempotencyKey, "idempotencyKey must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public UUID getId() {
        return id;
    }

    public UUID getCardId() {
        return cardId;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public WalletTrxType getType() {
        return type;
    }

    public long getAmountRp() {
        return amountRp;
    }

    public long getBalanceBeforeRp() {
        return balanceBeforeRp;
    }

    public long getBalanceAfterRp() {
        return balanceAfterRp;
    }

    public WalletTrxStatus getStatus() {
        return status;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean matchesPayload(UUID requestCardId, UUID requestSessionId, long requestAmountRp) {
        return this.cardId.equals(requestCardId)
                && this.sessionId.equals(requestSessionId)
                && this.amountRp == requestAmountRp;
    }
}

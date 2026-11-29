package com.cazka.card.payment.infrastructure.persistence;

import com.cazka.card.payment.domain.model.WalletTrxStatus;
import com.cazka.card.payment.domain.model.WalletTrxType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "wallet_transactions")
public class WalletTransactionJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "card_id", nullable = false, updatable = false)
    private UUID cardId;

    @Column(name = "session_id", nullable = false, updatable = false)
    private UUID sessionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, updatable = false, length = 20)
    private WalletTrxType type;

    @Column(name = "amount_rp", nullable = false, updatable = false)
    private long amountRp;

    @Column(name = "balance_before_rp", nullable = false, updatable = false)
    private long balanceBeforeRp;

    @Column(name = "balance_after_rp", nullable = false, updatable = false)
    private long balanceAfterRp;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, updatable = false, length = 40)
    private WalletTrxStatus status;

    @Column(
            name = "idempotency_key",
            nullable = false,
            unique = true,
            updatable = false,
            length = 100)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected WalletTransactionJpaEntity() {}

    public WalletTransactionJpaEntity(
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
        this.id = id;
        this.cardId = cardId;
        this.sessionId = sessionId;
        this.type = type;
        this.amountRp = amountRp;
        this.balanceBeforeRp = balanceBeforeRp;
        this.balanceAfterRp = balanceAfterRp;
        this.status = status;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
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
}

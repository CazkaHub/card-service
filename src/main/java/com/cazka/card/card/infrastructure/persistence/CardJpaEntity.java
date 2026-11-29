package com.cazka.card.card.infrastructure.persistence;

import com.cazka.card.card.domain.model.CardStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cards")
public class CardJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "uid_hash", nullable = false, unique = true, updatable = false, length = 64)
    private String uidHash;

    @Column(name = "balance_rp", nullable = false)
    private long balanceRp;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CardStatus status;

    @Column(name = "last_tap_at")
    private Instant lastTapAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    protected CardJpaEntity() {}

    public CardJpaEntity(
            UUID id,
            String uidHash,
            long balanceRp,
            CardStatus status,
            Instant lastTapAt,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.uidHash = uidHash;
        this.balanceRp = balanceRp;
        this.status = status;
        this.lastTapAt = lastTapAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getUidHash() {
        return uidHash;
    }

    public long getBalanceRp() {
        return balanceRp;
    }

    public CardStatus getStatus() {
        return status;
    }

    public Instant getLastTapAt() {
        return lastTapAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

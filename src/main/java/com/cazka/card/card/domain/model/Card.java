package com.cazka.card.card.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Card {

    private final UUID id;
    private final String uidHash;
    private final long balanceRp;
    private final CardStatus status;
    private final Instant lastTapAt;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Card(
            UUID id,
            String uidHash,
            long balanceRp,
            CardStatus status,
            Instant lastTapAt,
            Instant createdAt,
            Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.uidHash = Objects.requireNonNull(uidHash, "uidHash must not be null");
        if (balanceRp < 0) {
            throw new IllegalArgumentException("balanceRp must not be negative");
        }
        this.balanceRp = balanceRp;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.lastTapAt = lastTapAt;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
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

    public boolean isBlocked() {
        return status == CardStatus.BLOCKED;
    }

    public boolean isInDebounceWindow(Instant now, long debounceSeconds) {
        return lastTapAt != null && now.isBefore(lastTapAt.plusSeconds(debounceSeconds));
    }

    @Override
    public String toString() {
        return "Card{id=" + id + ", status=" + status + "}";
    }
}

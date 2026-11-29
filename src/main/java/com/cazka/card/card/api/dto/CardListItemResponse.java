package com.cazka.card.card.api.dto;

import com.cazka.card.card.domain.model.CardStatus;
import java.time.Instant;
import java.util.UUID;

public class CardListItemResponse {

    private final UUID id;
    private final String uidHash;
    private final long balance;
    private final CardStatus status;
    private final Instant lastTapAt;

    public CardListItemResponse(
            UUID id, String uidHash, long balance, CardStatus status, Instant lastTapAt) {
        this.id = id;
        this.uidHash = uidHash;
        this.balance = balance;
        this.status = status;
        this.lastTapAt = lastTapAt;
    }

    public UUID getId() {
        return id;
    }

    public String getUidHash() {
        return uidHash;
    }

    public long getBalance() {
        return balance;
    }

    public CardStatus getStatus() {
        return status;
    }

    public Instant getLastTapAt() {
        return lastTapAt;
    }

    @Override
    public String toString() {
        return "CardListItemResponse{id=" + id + ", status=" + status + "}";
    }
}

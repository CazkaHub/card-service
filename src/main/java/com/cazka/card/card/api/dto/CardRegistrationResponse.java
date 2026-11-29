package com.cazka.card.card.api.dto;

import com.cazka.card.card.domain.model.CardStatus;
import java.time.Instant;
import java.util.UUID;

public class CardRegistrationResponse {

    private final UUID id;
    private final String uidHash;
    private final long balance;
    private final CardStatus status;
    private final Instant createdAt;

    public CardRegistrationResponse(
            UUID id, String uidHash, long balance, CardStatus status, Instant createdAt) {
        this.id = id;
        this.uidHash = uidHash;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "CardRegistrationResponse{id=" + id + ", status=" + status + "}";
    }
}

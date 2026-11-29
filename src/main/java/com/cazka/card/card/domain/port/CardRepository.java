package com.cazka.card.card.domain.port;

import com.cazka.card.card.domain.model.Card;
import com.cazka.card.card.domain.model.CardStatus;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;

public interface CardRepository {

    Card save(Card card);

    boolean existsByUidHash(String uidHash);

    Optional<Card> findByUidHashForUpdate(String uidHash);

    Optional<Card> findByIdForUpdate(UUID cardId);

    void updateLastTapAt(UUID cardId, Instant lastTapAt, Instant updatedAt);

    void updateBalance(UUID cardId, long newBalanceRp, Instant updatedAt);

    Page<Card> findAll(CardStatus statusFilter, int pageZeroBased, int limit);
}

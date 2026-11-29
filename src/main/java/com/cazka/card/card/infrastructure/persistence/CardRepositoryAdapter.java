package com.cazka.card.card.infrastructure.persistence;

import com.cazka.card.card.domain.model.Card;
import com.cazka.card.card.domain.model.CardStatus;
import com.cazka.card.card.domain.port.CardRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

@Repository
public class CardRepositoryAdapter implements CardRepository {

    private final SpringDataCardRepository springDataRepository;

    public CardRepositoryAdapter(SpringDataCardRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Card save(Card card) {
        CardJpaEntity entity =
                new CardJpaEntity(
                        card.getId(),
                        card.getUidHash(),
                        card.getBalanceRp(),
                        card.getStatus(),
                        card.getLastTapAt(),
                        card.getCreatedAt(),
                        card.getUpdatedAt());
        return toDomain(springDataRepository.saveAndFlush(entity));
    }

    @Override
    public boolean existsByUidHash(String uidHash) {
        return springDataRepository.existsByUidHash(uidHash);
    }

    @Override
    public Optional<Card> findByUidHashForUpdate(String uidHash) {
        return springDataRepository.findByUidHashForUpdate(uidHash).map(this::toDomain);
    }

    @Override
    public Optional<Card> findByIdForUpdate(UUID cardId) {
        return springDataRepository.findByIdForUpdate(cardId).map(this::toDomain);
    }

    @Override
    public void updateLastTapAt(UUID cardId, Instant lastTapAt, Instant updatedAt) {
        springDataRepository.updateLastTapAt(cardId, lastTapAt, updatedAt);
    }

    @Override
    public void updateBalance(UUID cardId, long newBalanceRp, Instant updatedAt) {
        springDataRepository.updateBalance(cardId, newBalanceRp, updatedAt);
    }

    @Override
    public Page<Card> findAll(CardStatus statusFilter, int pageZeroBased, int limit) {
        PageRequest pageable = PageRequest.of(pageZeroBased, limit);
        Page<CardJpaEntity> entities =
                statusFilter == null
                        ? springDataRepository.findAllOrdered(pageable)
                        : springDataRepository.findByStatusOrdered(statusFilter, pageable);
        return entities.map(this::toDomain);
    }

    private Card toDomain(CardJpaEntity entity) {
        return new Card(
                entity.getId(),
                entity.getUidHash(),
                entity.getBalanceRp(),
                entity.getStatus(),
                entity.getLastTapAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}

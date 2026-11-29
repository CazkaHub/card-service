package com.cazka.card.payment.infrastructure.persistence;

import com.cazka.card.payment.domain.model.WalletTransaction;
import com.cazka.card.payment.domain.port.WalletTransactionRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class WalletTransactionRepositoryAdapter implements WalletTransactionRepository {

    private final SpringDataWalletTransactionRepository springDataRepository;

    public WalletTransactionRepositoryAdapter(
            SpringDataWalletTransactionRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public WalletTransaction save(WalletTransaction transaction) {
        WalletTransactionJpaEntity entity =
                new WalletTransactionJpaEntity(
                        transaction.getId(),
                        transaction.getCardId(),
                        transaction.getSessionId(),
                        transaction.getType(),
                        transaction.getAmountRp(),
                        transaction.getBalanceBeforeRp(),
                        transaction.getBalanceAfterRp(),
                        transaction.getStatus(),
                        transaction.getIdempotencyKey(),
                        transaction.getCreatedAt());
        return toDomain(springDataRepository.saveAndFlush(entity));
    }

    @Override
    public Optional<WalletTransaction> findByIdempotencyKey(String idempotencyKey) {
        return springDataRepository.findByIdempotencyKey(idempotencyKey).map(this::toDomain);
    }

    private WalletTransaction toDomain(WalletTransactionJpaEntity entity) {
        return new WalletTransaction(
                entity.getId(),
                entity.getCardId(),
                entity.getSessionId(),
                entity.getType(),
                entity.getAmountRp(),
                entity.getBalanceBeforeRp(),
                entity.getBalanceAfterRp(),
                entity.getStatus(),
                entity.getIdempotencyKey(),
                entity.getCreatedAt());
    }
}

package com.cazka.card.payment.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataWalletTransactionRepository
        extends JpaRepository<WalletTransactionJpaEntity, UUID> {

    Optional<WalletTransactionJpaEntity> findByIdempotencyKey(String idempotencyKey);
}

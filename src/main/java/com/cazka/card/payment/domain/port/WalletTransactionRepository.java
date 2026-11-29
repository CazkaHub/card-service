package com.cazka.card.payment.domain.port;

import com.cazka.card.payment.domain.model.WalletTransaction;
import java.util.Optional;

public interface WalletTransactionRepository {

    WalletTransaction save(WalletTransaction transaction);

    Optional<WalletTransaction> findByIdempotencyKey(String idempotencyKey);
}

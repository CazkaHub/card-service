package com.cazka.card.payment.application;

import com.cazka.card.card.domain.exception.CardNotFoundException;
import com.cazka.card.card.domain.model.Card;
import com.cazka.card.card.domain.port.CardRepository;
import com.cazka.card.payment.domain.exception.IdempotencyConflictException;
import com.cazka.card.payment.domain.model.WalletTransaction;
import com.cazka.card.payment.domain.model.WalletTrxStatus;
import com.cazka.card.payment.domain.model.WalletTrxType;
import com.cazka.card.payment.domain.port.WalletTransactionRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChargeCardUseCase {

    private static final Logger log = LoggerFactory.getLogger(ChargeCardUseCase.class);
    private static final String OPERATION = "CARD_CHARGE";

    private final CardRepository cardRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final Clock clock;

    public ChargeCardUseCase(
            CardRepository cardRepository,
            WalletTransactionRepository walletTransactionRepository,
            Clock clock) {
        this.cardRepository = cardRepository;
        this.walletTransactionRepository = walletTransactionRepository;
        this.clock = clock;
    }

    @Transactional
    public ChargeResult execute(UUID cardId, UUID sessionId, long amountRp, String idempotencyKey) {
        long startNanos = System.nanoTime();
        MDC.put("operation", OPERATION);
        MDC.put("cardId", cardId.toString());
        MDC.put("sessionId", sessionId.toString());
        try {
            Optional<WalletTransaction> existingOpt =
                    walletTransactionRepository.findByIdempotencyKey(idempotencyKey);
            if (existingOpt.isPresent()) {
                return handleReplay(existingOpt.get(), cardId, sessionId, amountRp, startNanos);
            }

            Card card =
                    cardRepository
                            .findByIdForUpdate(cardId)
                            .orElseThrow(CardNotFoundException::new);

            // Double-check idempotency after acquiring card row lock to handle parallel retries
            Optional<WalletTransaction> afterLockOpt =
                    walletTransactionRepository.findByIdempotencyKey(idempotencyKey);
            if (afterLockOpt.isPresent()) {
                return handleReplay(afterLockOpt.get(), cardId, sessionId, amountRp, startNanos);
            }

            if (card.isBlocked()) {
                logOutcome(startNanos, "REJECTED", "REJECTED_CARD_BLOCKED", null);
                return ChargeResult.cardBlocked(card.getBalanceRp(), amountRp);
            }

            Instant now = clock.instant();
            long balanceBefore = card.getBalanceRp();
            UUID transactionId = UUID.randomUUID();

            if (balanceBefore < amountRp) {
                WalletTransaction failedTrx =
                        new WalletTransaction(
                                transactionId,
                                cardId,
                                sessionId,
                                WalletTrxType.CHARGE_PAYMENT,
                                amountRp,
                                balanceBefore,
                                balanceBefore,
                                WalletTrxStatus.FAILED_INSUFFICIENT_BALANCE,
                                idempotencyKey,
                                now);
                walletTransactionRepository.save(failedTrx);
                logOutcome(startNanos, "REJECTED", "REJECTED_LOW_BALANCE", transactionId);
                return ChargeResult.insufficientBalance(transactionId, balanceBefore, amountRp);
            }

            long balanceAfter = Math.subtractExact(balanceBefore, amountRp);
            cardRepository.updateBalance(cardId, balanceAfter, now);

            WalletTransaction successTrx =
                    new WalletTransaction(
                            transactionId,
                            cardId,
                            sessionId,
                            WalletTrxType.CHARGE_PAYMENT,
                            amountRp,
                            balanceBefore,
                            balanceAfter,
                            WalletTrxStatus.SUCCESS,
                            idempotencyKey,
                            now);
            walletTransactionRepository.save(successTrx);

            logOutcome(startNanos, "SUCCESS", null, transactionId);
            return ChargeResult.success(transactionId, balanceBefore, balanceAfter);
        } finally {
            MDC.remove("operation");
            MDC.remove("durationMs");
            MDC.remove("outcome");
            MDC.remove("errorCode");
            MDC.remove("cardId");
            MDC.remove("sessionId");
            MDC.remove("transactionId");
        }
    }

    private ChargeResult handleReplay(
            WalletTransaction existing,
            UUID cardId,
            UUID sessionId,
            long amountRp,
            long startNanos) {
        if (!existing.matchesPayload(cardId, sessionId, amountRp)) {
            logOutcome(startNanos, "REJECTED", "ERR_IDEMPOTENCY_CONFLICT", existing.getId());
            throw new IdempotencyConflictException();
        }
        boolean success = existing.getStatus() == WalletTrxStatus.SUCCESS;
        Long required = success ? null : existing.getAmountRp();
        Long shortfall = success ? null : existing.getAmountRp() - existing.getBalanceBeforeRp();
        String failureCode = success ? null : "REJECTED_LOW_BALANCE";

        MDC.put("operation", "CARD_IDEMPOTENT_REPLAY");
        logOutcome(startNanos, "REPLAY", failureCode, existing.getId());
        return ChargeResult.idempotentReplay(
                success,
                existing.getId(),
                existing.getBalanceBeforeRp(),
                existing.getBalanceAfterRp(),
                required,
                shortfall,
                failureCode);
    }

    private void logOutcome(long startNanos, String outcome, String errorCode, UUID transactionId) {
        long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
        MDC.put("durationMs", String.valueOf(durationMs));
        MDC.put("outcome", outcome);
        if (errorCode != null) {
            MDC.put("errorCode", errorCode);
        }
        if (transactionId != null) {
            MDC.put("transactionId", transactionId.toString());
        }
        if ("SUCCESS".equals(outcome) || "REPLAY".equals(outcome)) {
            log.info("Card charge processed");
        } else {
            log.warn("Card charge rejected");
        }
    }
}

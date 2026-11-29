package com.cazka.card.card.application;

import com.cazka.card.card.domain.model.Card;
import com.cazka.card.card.domain.policy.UidHashValidator;
import com.cazka.card.card.domain.port.CardRepository;
import com.cazka.card.config.CardProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VerifyCardForTapInUseCase {

    private static final Logger log = LoggerFactory.getLogger(VerifyCardForTapInUseCase.class);
    private static final String OPERATION = "CARD_VERIFY_TAP_IN";

    private final CardRepository cardRepository;
    private final UidHashValidator uidHashValidator;
    private final CardProperties cardProperties;
    private final Clock clock;

    public VerifyCardForTapInUseCase(
            CardRepository cardRepository,
            UidHashValidator uidHashValidator,
            CardProperties cardProperties,
            Clock clock) {
        this.cardRepository = cardRepository;
        this.uidHashValidator = uidHashValidator;
        this.cardProperties = cardProperties;
        this.clock = clock;
    }

    @Transactional
    public VerifyTapInResult execute(String rawUidHash, long minBalanceRequired) {
        long startNanos = System.nanoTime();
        MDC.put("operation", OPERATION);
        try {
            String normalizedHash = uidHashValidator.validateAndNormalize(rawUidHash);
            Optional<Card> optionalCard = cardRepository.findByUidHashForUpdate(normalizedHash);
            if (optionalCard.isEmpty()) {
                logOutcome(startNanos, "REJECTED", "REJECTED_UNREGISTERED_CARD", null);
                return VerifyTapInResult.rejected(
                        null, null, "REJECTED_UNREGISTERED_CARD", "Kartu tidak terdaftar.");
            }

            Card card = optionalCard.get();
            if (card.isBlocked()) {
                logOutcome(
                        startNanos, "REJECTED", "REJECTED_CARD_BLOCKED", card.getId().toString());
                return VerifyTapInResult.rejected(
                        card.getId(),
                        card.getBalanceRp(),
                        "REJECTED_CARD_BLOCKED",
                        "Kartu diblokir dan tidak dapat digunakan.");
            }

            Instant now = clock.instant();
            long debounceSeconds = cardProperties.getCard().getDebounceSeconds();
            if (card.isInDebounceWindow(now, debounceSeconds)) {
                logOutcome(
                        startNanos, "REJECTED", "REJECTED_DEBOUNCE_TAP", card.getId().toString());
                return VerifyTapInResult.rejected(
                        card.getId(),
                        card.getBalanceRp(),
                        "REJECTED_DEBOUNCE_TAP",
                        "Tap terlalu cepat, harap tunggu " + debounceSeconds + " detik.");
            }

            if (card.getBalanceRp() < minBalanceRequired) {
                logOutcome(startNanos, "REJECTED", "REJECTED_LOW_BALANCE", card.getId().toString());
                return VerifyTapInResult.rejected(
                        card.getId(),
                        card.getBalanceRp(),
                        "REJECTED_LOW_BALANCE",
                        "Saldo kartu di bawah batas minimum untuk memulai sesi.");
            }

            cardRepository.updateLastTapAt(card.getId(), now, now);
            logOutcome(startNanos, "SUCCESS", null, card.getId().toString());
            return VerifyTapInResult.valid(card.getId(), card.getBalanceRp());
        } finally {
            MDC.remove("operation");
            MDC.remove("durationMs");
            MDC.remove("outcome");
            MDC.remove("errorCode");
            MDC.remove("cardId");
        }
    }

    private void logOutcome(long startNanos, String outcome, String errorCode, String cardId) {
        long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
        MDC.put("durationMs", String.valueOf(durationMs));
        MDC.put("outcome", outcome);
        if (errorCode != null) {
            MDC.put("errorCode", errorCode);
        }
        if (cardId != null) {
            MDC.put("cardId", cardId);
        }
        if ("SUCCESS".equals(outcome)) {
            log.info("Card verified for Tap In");
        } else {
            log.warn("Card Tap In verification rejected");
        }
    }
}

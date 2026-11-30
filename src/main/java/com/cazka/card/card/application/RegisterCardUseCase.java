package com.cazka.card.card.application;

import com.cazka.card.card.domain.exception.CardAlreadyExistsException;
import com.cazka.card.card.domain.model.Card;
import com.cazka.card.card.domain.model.CardStatus;
import com.cazka.card.card.domain.policy.UidHashValidator;
import com.cazka.card.card.domain.port.CardRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterCardUseCase {

    private static final Logger log = LoggerFactory.getLogger(RegisterCardUseCase.class);
    private static final String OPERATION = "CARD_REGISTER";

    private final CardRepository cardRepository;
    private final UidHashValidator uidHashValidator;
    private final Clock clock;

    public RegisterCardUseCase(
            CardRepository cardRepository, UidHashValidator uidHashValidator, Clock clock) {
        this.cardRepository = cardRepository;
        this.uidHashValidator = uidHashValidator;
        this.clock = clock;
    }

    @Transactional
    public Card execute(String rawUidHash, UUID actorUserId) {
        long startNanos = System.nanoTime();
        MDC.put("operation", OPERATION);
        if (actorUserId != null) {
            MDC.put("userId", actorUserId.toString());
        }
        try {
            String normalizedHash = uidHashValidator.validateAndNormalize(rawUidHash);
            if (cardRepository.existsByUidHash(normalizedHash)) {
                throw new CardAlreadyExistsException();
            }

            Instant now = clock.instant();
            // New cards always start at 0 Rp; CAZKA has no balance seeder or top-up flow.
            Card newCard =
                    new Card(
                            UUID.randomUUID(),
                            normalizedHash,
                            0L,
                            CardStatus.ACTIVE,
                            null,
                            now,
                            now);

            Card saved;
            try {
                saved = cardRepository.save(newCard);
            } catch (DataIntegrityViolationException ex) {
                throw new CardAlreadyExistsException();
            }

            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            MDC.put("durationMs", String.valueOf(durationMs));
            MDC.put("outcome", "SUCCESS");
            MDC.put("cardId", saved.getId().toString());
            log.info("RFID card registered");
            return saved;
        } catch (CardAlreadyExistsException ex) {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            MDC.put("durationMs", String.valueOf(durationMs));
            MDC.put("outcome", "REJECTED");
            MDC.put("errorCode", ex.getErrorCode());
            log.warn("Duplicate RFID card registration rejected");
            throw ex;
        } finally {
            MDC.remove("operation");
            MDC.remove("durationMs");
            MDC.remove("outcome");
            MDC.remove("errorCode");
            MDC.remove("userId");
            MDC.remove("cardId");
        }
    }
}

package com.cazka.card.card.application;

import com.cazka.card.card.domain.exception.InvalidPaginationException;
import com.cazka.card.card.domain.model.Card;
import com.cazka.card.card.domain.model.CardStatus;
import com.cazka.card.card.domain.port.CardRepository;
import com.cazka.card.config.CardProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListCardsUseCase {

    private static final Logger log = LoggerFactory.getLogger(ListCardsUseCase.class);
    private static final String OPERATION = "CARD_LIST";

    private final CardRepository cardRepository;
    private final CardProperties cardProperties;

    public ListCardsUseCase(CardRepository cardRepository, CardProperties cardProperties) {
        this.cardRepository = cardRepository;
        this.cardProperties = cardProperties;
    }

    @Transactional(readOnly = true)
    public Page<Card> execute(Integer page, Integer limit, String statusParam) {
        long startNanos = System.nanoTime();
        MDC.put("operation", OPERATION);
        try {
            int resolvedPage = page != null ? page : 1;
            int resolvedLimit =
                    limit != null ? limit : cardProperties.getCard().getDefaultPageSize();
            int maxPageSize = cardProperties.getCard().getMaxPageSize();

            if (resolvedPage < 1 || resolvedLimit < 1 || resolvedLimit > maxPageSize) {
                throw new InvalidPaginationException(
                        "Parameter page minimal 1 dan limit antara 1 sampai " + maxPageSize);
            }

            CardStatus statusFilter = null;
            if (statusParam != null && !statusParam.isBlank()) {
                try {
                    statusFilter = CardStatus.valueOf(statusParam.trim().toUpperCase());
                } catch (IllegalArgumentException ex) {
                    throw new InvalidPaginationException(
                            "Filter status kartu hanya mendukung ACTIVE atau BLOCKED");
                }
            }

            Page<Card> cards =
                    cardRepository.findAll(statusFilter, resolvedPage - 1, resolvedLimit);

            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            MDC.put("durationMs", String.valueOf(durationMs));
            MDC.put("outcome", "SUCCESS");
            log.info("Card list retrieved");
            return cards;
        } catch (InvalidPaginationException ex) {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            MDC.put("durationMs", String.valueOf(durationMs));
            MDC.put("outcome", "REJECTED");
            MDC.put("errorCode", ex.getErrorCode());
            log.warn("Invalid card list query parameters");
            throw ex;
        } finally {
            MDC.remove("operation");
            MDC.remove("durationMs");
            MDC.remove("outcome");
            MDC.remove("errorCode");
        }
    }
}

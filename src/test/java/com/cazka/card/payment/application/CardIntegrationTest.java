package com.cazka.card.payment.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cazka.card.card.domain.model.CardStatus;
import com.cazka.card.card.infrastructure.persistence.CardJpaEntity;
import com.cazka.card.card.infrastructure.persistence.SpringDataCardRepository;
import com.cazka.card.payment.infrastructure.persistence.SpringDataWalletTransactionRepository;
import com.cazka.card.support.TestJwtSupport;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CardIntegrationTest {

    private static final String HASH_1 =
            "f6a622d446d02109b88d823b5e7331999117d63386796370f74a3822146c31c4";
    private static final String HASH_2 =
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    private static final String HASH_BLOCKED =
            "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";

    @Autowired private MockMvc mockMvc;
    @Autowired private SpringDataCardRepository cardRepository;
    @Autowired private SpringDataWalletTransactionRepository walletTransactionRepository;

    private String ownerToken;
    private String operatorToken;

    @DynamicPropertySource
    static void registerJwtPublicKey(DynamicPropertyRegistry registry) {
        registry.add("cazka.security.jwt.public-key", TestJwtSupport::publicKeyPem);
    }

    @BeforeEach
    void setUp() {
        walletTransactionRepository.deleteAll();
        cardRepository.deleteAll();
        ownerToken = TestJwtSupport.createToken(UUID.randomUUID(), "owner_admin", "OWNER", 900L);
        operatorToken =
                TestJwtSupport.createToken(UUID.randomUUID(), "operator_1", "OPERATOR", 900L);
    }

    @Test
    void registerListAndValidateErrorsShouldFollowContract() throws Exception {
        String requestId = "req-crd-001";

        // Register card (API-CRD-02)
        mockMvc.perform(
                        post("/api/v1/cards")
                                .header("X-Request-Id", requestId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + operatorToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"uidHash\":\"" + HASH_1 + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("X-Request-Id", requestId))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value("CARD_REGISTERED"))
                .andExpect(jsonPath("$.data.balance").value(0))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        // Duplicate registration -> 409 ERR_CARD_ALREADY_EXISTS
        mockMvc.perform(
                        post("/api/v1/cards")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"uidHash\":\"" + HASH_1 + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ERR_CARD_ALREADY_EXISTS"));

        // Invalid hash -> 400 ERR_INVALID_UID_HASH
        mockMvc.perform(
                        post("/api/v1/cards")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"uidHash\":\"not-a-valid-hash\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ERR_INVALID_UID_HASH"));

        // List cards (API-CRD-01)
        mockMvc.perform(
                        get("/api/v1/cards?page=1&limit=10&status=ACTIVE")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + operatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].uidHash").value(HASH_1));

        // Invalid pagination -> 400 ERR_INVALID_PAGINATION
        mockMvc.perform(
                        get("/api/v1/cards?page=0&limit=10")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ERR_INVALID_PAGINATION"));
    }

    @Test
    void tapInVerificationShouldCoverAllRejectionAndSuccessCases() throws Exception {
        Instant now = Instant.now();
        UUID activeCardId = UUID.randomUUID();
        cardRepository.save(
                new CardJpaEntity(activeCardId, HASH_1, 50000L, CardStatus.ACTIVE, null, now, now));
        cardRepository.save(
                new CardJpaEntity(
                        UUID.randomUUID(),
                        HASH_BLOCKED,
                        50000L,
                        CardStatus.BLOCKED,
                        null,
                        now,
                        now));

        // Unregistered card
        mockMvc.perform(
                        post("/internal/v1/cards/verify-for-tapin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"cardUidHash\":\""
                                                + HASH_2
                                                + "\",\"minBalanceRequired\":15000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(false))
                .andExpect(jsonPath("$.rejectionCode").value("REJECTED_UNREGISTERED_CARD"));

        // Blocked card
        mockMvc.perform(
                        post("/internal/v1/cards/verify-for-tapin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"cardUidHash\":\""
                                                + HASH_BLOCKED
                                                + "\",\"minBalanceRequired\":15000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(false))
                .andExpect(jsonPath("$.rejectionCode").value("REJECTED_CARD_BLOCKED"));

        // Low balance
        mockMvc.perform(
                        post("/internal/v1/cards/verify-for-tapin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"cardUidHash\":\""
                                                + HASH_1
                                                + "\",\"minBalanceRequired\":60000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(false))
                .andExpect(jsonPath("$.rejectionCode").value("REJECTED_LOW_BALANCE"));

        // Valid Tap In -> sets last_tap_at
        mockMvc.perform(
                        post("/internal/v1/cards/verify-for-tapin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"cardUidHash\":\""
                                                + HASH_1
                                                + "\",\"minBalanceRequired\":15000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.cardId").value(activeCardId.toString()))
                .andExpect(jsonPath("$.currentBalance").value(50000));

        // Immediate second tap within 3s -> REJECTED_DEBOUNCE_TAP
        mockMvc.perform(
                        post("/internal/v1/cards/verify-for-tapin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"cardUidHash\":\""
                                                + HASH_1
                                                + "\",\"minBalanceRequired\":15000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(false))
                .andExpect(jsonPath("$.rejectionCode").value("REJECTED_DEBOUNCE_TAP"));
    }

    @Test
    void chargeCardShouldHandleSuccessIdempotentReplayConflictAndInsufficientBalance()
            throws Exception {
        Instant now = Instant.now();
        UUID cardId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        cardRepository.save(
                new CardJpaEntity(cardId, HASH_1, 10000L, CardStatus.ACTIVE, null, now, now));

        // 1. Successful atomic charge: 10000 - 6500 = 3500
        mockMvc.perform(
                        post("/internal/v1/cards/charge")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "cardId": "%s",
                                          "sessionId": "%s",
                                          "amount": 6500,
                                          "idempotencyKey": "idem-charge-001"
                                        }
                                        """
                                                .formatted(cardId, sessionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentSuccess").value(true))
                .andExpect(jsonPath("$.balanceBefore").value(10000))
                .andExpect(jsonPath("$.balanceAfter").value(3500));

        assertThat(cardRepository.findById(cardId).orElseThrow().getBalanceRp()).isEqualTo(3500L);

        // 2. Idempotent replay with same key & payload -> 409 with isIdempotentReplay=true, NO 2nd
        // debit
        mockMvc.perform(
                        post("/internal/v1/cards/charge")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "cardId": "%s",
                                          "sessionId": "%s",
                                          "amount": 6500,
                                          "idempotencyKey": "idem-charge-001"
                                        }
                                        """
                                                .formatted(cardId, sessionId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.paymentSuccess").value(true))
                .andExpect(jsonPath("$.isIdempotentReplay").value(true))
                .andExpect(jsonPath("$.balanceAfter").value(3500));

        assertThat(cardRepository.findById(cardId).orElseThrow().getBalanceRp()).isEqualTo(3500L);

        // 3. Same key with DIFFERENT payload -> 409 ERR_IDEMPOTENCY_CONFLICT
        mockMvc.perform(
                        post("/internal/v1/cards/charge")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "cardId": "%s",
                                          "sessionId": "%s",
                                          "amount": 1000,
                                          "idempotencyKey": "idem-charge-001"
                                        }
                                        """
                                                .formatted(cardId, sessionId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ERR_IDEMPOTENCY_CONFLICT"));

        // 4. Insufficient balance (3500 < 8500) -> 422 REJECTED_LOW_BALANCE, balance unchanged,
        // ledger saved
        mockMvc.perform(
                        post("/internal/v1/cards/charge")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {
                                          "cardId": "%s",
                                          "sessionId": "%s",
                                          "amount": 8500,
                                          "idempotencyKey": "idem-charge-002"
                                        }
                                        """
                                                .formatted(cardId, UUID.randomUUID())))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.paymentSuccess").value(false))
                .andExpect(jsonPath("$.balanceBefore").value(3500))
                .andExpect(jsonPath("$.balanceAfter").value(3500))
                .andExpect(jsonPath("$.requiredAmount").value(8500))
                .andExpect(jsonPath("$.shortfallAmount").value(5000))
                .andExpect(jsonPath("$.failureCode").value("REJECTED_LOW_BALANCE"));

        assertThat(cardRepository.findById(cardId).orElseThrow().getBalanceRp()).isEqualTo(3500L);
        assertThat(walletTransactionRepository.findAll()).hasSize(2);
    }
}

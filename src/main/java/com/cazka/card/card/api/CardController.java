package com.cazka.card.card.api;

import com.cazka.card.card.api.dto.CardListItemResponse;
import com.cazka.card.card.api.dto.CardRegistrationResponse;
import com.cazka.card.card.api.dto.RegisterCardRequest;
import com.cazka.card.card.application.ListCardsUseCase;
import com.cazka.card.card.application.RegisterCardUseCase;
import com.cazka.card.card.domain.model.Card;
import com.cazka.card.common.response.ApiResponse;
import com.cazka.card.common.response.PageMeta;
import com.cazka.card.config.JwtPrincipal;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cards")
public class CardController {

    private final ListCardsUseCase listCardsUseCase;
    private final RegisterCardUseCase registerCardUseCase;
    private final Clock clock;

    public CardController(
            ListCardsUseCase listCardsUseCase,
            RegisterCardUseCase registerCardUseCase,
            Clock clock) {
        this.listCardsUseCase = listCardsUseCase;
        this.registerCardUseCase = registerCardUseCase;
        this.clock = clock;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CardListItemResponse>>> listCards(
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "limit", required = false) Integer limit,
            @RequestParam(name = "status", required = false) String status) {
        Page<Card> result = listCardsUseCase.execute(page, limit, status);
        List<CardListItemResponse> items =
                result.getContent().stream()
                        .map(card ->
                                new CardListItemResponse(
                                        card.getId(),
                                        card.getUidHash(),
                                        card.getBalanceRp(),
                                        card.getStatus(),
                                        card.getLastTapAt()))
                        .toList();
        PageMeta meta =
                new PageMeta(
                        result.getNumber() + 1,
                        result.getSize(),
                        result.getTotalElements(),
                        result.getTotalPages());
        return ResponseEntity.ok(
                ApiResponse.okPaged(
                        "SUCCESS", "Daftar kartu berhasil diambil", items, meta, clock.instant()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CardRegistrationResponse>> registerCard(
            @RequestBody RegisterCardRequest request, Authentication authentication) {
        UUID actorUserId = extractActorId(authentication);
        Card registered = registerCardUseCase.execute(request.getUidHash(), actorUserId);
        CardRegistrationResponse data =
                new CardRegistrationResponse(
                        registered.getId(),
                        registered.getUidHash(),
                        registered.getBalanceRp(),
                        registered.getStatus(),
                        registered.getCreatedAt());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponse.ok(
                                "CARD_REGISTERED",
                                "Kartu berhasil didaftarkan",
                                data,
                                clock.instant()));
    }

    private UUID extractActorId(Authentication authentication) {
        if (authentication != null
                && authentication.getPrincipal() instanceof JwtPrincipal principal) {
            return principal.getUserId();
        }
        return null;
    }
}

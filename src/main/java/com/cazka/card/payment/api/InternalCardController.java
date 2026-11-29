package com.cazka.card.payment.api;

import com.cazka.card.card.application.VerifyCardForTapInUseCase;
import com.cazka.card.card.application.VerifyTapInResult;
import com.cazka.card.payment.api.dto.ChargeCardRequest;
import com.cazka.card.payment.api.dto.ChargeCardResponse;
import com.cazka.card.payment.api.dto.VerifyCardForTapInRequest;
import com.cazka.card.payment.api.dto.VerifyCardForTapInResponse;
import com.cazka.card.payment.application.ChargeCardUseCase;
import com.cazka.card.payment.application.ChargeResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/cards")
public class InternalCardController {

    private final VerifyCardForTapInUseCase verifyCardForTapInUseCase;
    private final ChargeCardUseCase chargeCardUseCase;

    public InternalCardController(
            VerifyCardForTapInUseCase verifyCardForTapInUseCase,
            ChargeCardUseCase chargeCardUseCase) {
        this.verifyCardForTapInUseCase = verifyCardForTapInUseCase;
        this.chargeCardUseCase = chargeCardUseCase;
    }

    @PostMapping("/verify-for-tapin")
    public ResponseEntity<VerifyCardForTapInResponse> verifyForTapIn(
            @Valid @RequestBody VerifyCardForTapInRequest request) {
        VerifyTapInResult result =
                verifyCardForTapInUseCase.execute(
                        request.getCardUidHash(), request.getMinBalanceRequired());
        VerifyCardForTapInResponse body =
                new VerifyCardForTapInResponse(
                        result.isValid(),
                        result.getCardId(),
                        result.getCurrentBalance(),
                        result.getRejectionCode(),
                        result.getMessage());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/charge")
    public ResponseEntity<ChargeCardResponse> chargeCard(
            @Valid @RequestBody ChargeCardRequest request) {
        ChargeResult result =
                chargeCardUseCase.execute(
                        request.getCardId(),
                        request.getSessionId(),
                        request.getAmount(),
                        request.getIdempotencyKey());
        ChargeCardResponse body =
                new ChargeCardResponse(
                        result.isPaymentSuccess(),
                        result.isIdempotentReplay() ? Boolean.TRUE : null,
                        result.getTransactionId(),
                        result.getBalanceBefore(),
                        result.getBalanceAfter(),
                        result.getRequiredAmount(),
                        result.getShortfallAmount(),
                        result.getFailureCode(),
                        result.getMessage());

        if (result.isIdempotentReplay()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }
        if (!result.isPaymentSuccess()) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
        }
        return ResponseEntity.ok(body);
    }
}

package com.cazka.card.payment.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class VerifyCardForTapInRequest {

    @NotBlank(message = "cardUidHash wajib diisi")
    private String cardUidHash;

    @NotNull(message = "minBalanceRequired wajib diisi")
    @Min(value = 0, message = "minBalanceRequired tidak boleh negatif")
    private Long minBalanceRequired;

    public VerifyCardForTapInRequest() {}

    public VerifyCardForTapInRequest(String cardUidHash, Long minBalanceRequired) {
        this.cardUidHash = cardUidHash;
        this.minBalanceRequired = minBalanceRequired;
    }

    public String getCardUidHash() {
        return cardUidHash;
    }

    public void setCardUidHash(String cardUidHash) {
        this.cardUidHash = cardUidHash;
    }

    public Long getMinBalanceRequired() {
        return minBalanceRequired;
    }

    public void setMinBalanceRequired(Long minBalanceRequired) {
        this.minBalanceRequired = minBalanceRequired;
    }

    @Override
    public String toString() {
        return "VerifyCardForTapInRequest{redacted}";
    }
}

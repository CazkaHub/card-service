package com.cazka.card.card.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cazka.card.card.domain.exception.InvalidUidHashException;
import com.cazka.card.card.domain.policy.UidHashValidator;
import org.junit.jupiter.api.Test;

class UidHashValidatorTest {

    private final UidHashValidator validator = new UidHashValidator();

    @Test
    void shouldAcceptValid64HexAndNormalizeToLowercase() {
        String upper = "F6A622D446D02109B88D823B5E7331999117D63386796370F74A3822146C31C4";
        assertThat(validator.validateAndNormalize(upper)).isEqualTo(upper.toLowerCase());
    }

    @Test
    void shouldRejectShortLongOrNonHexUidHash() {
        assertThatThrownBy(() -> validator.validateAndNormalize("abc123"))
                .isInstanceOf(InvalidUidHashException.class);
        assertThatThrownBy(() ->
                        validator.validateAndNormalize(
                                "z6a622d446d02109b88d823b5e7331999117d63386796370f74a3822146c31c4"))
                .isInstanceOf(InvalidUidHashException.class);
        assertThatThrownBy(() -> validator.validateAndNormalize(null))
                .isInstanceOf(InvalidUidHashException.class);
    }
}

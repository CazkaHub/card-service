package com.cazka.card.card.domain.policy;

import com.cazka.card.card.domain.exception.InvalidUidHashException;
import java.util.Locale;
import java.util.regex.Pattern;

public class UidHashValidator {

    private static final Pattern SHA256_HEX_PATTERN = Pattern.compile("^[0-9a-fA-F]{64}$");

    public String validateAndNormalize(String uidHash) {
        if (uidHash == null || !SHA256_HEX_PATTERN.matcher(uidHash.trim()).matches()) {
            throw new InvalidUidHashException();
        }
        return uidHash.trim().toLowerCase(Locale.ROOT);
    }
}

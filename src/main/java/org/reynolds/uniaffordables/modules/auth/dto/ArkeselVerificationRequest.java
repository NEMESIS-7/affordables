package org.reynolds.uniaffordables.modules.auth.dto;

public record ArkeselVerificationRequest(
        String code,
        String number
) {
}

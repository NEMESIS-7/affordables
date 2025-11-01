package org.reynolds.uniaffordables.modules.auth.dto;

public record ArkeselResponse(
        String code,
        String ussd_code,
        String message
) {
}
package org.reynolds.uniaffordables.modules.auth.dto;

public record ArkeselSMSPayload(
        int expiry,
        int length,
        String medium,
        String message,
        String number,
        String sender_id,
        String type
) {
}
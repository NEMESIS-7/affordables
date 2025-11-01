package org.reynolds.uniaffordables.modules.review.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;

public record ReviewView(
        UUID reviewId,
        UUID userId,
        UUID productId,
        UUID sellerId,
        BigDecimal rating,
        String title,
        String comment,
        Timestamp createdAt,
        Timestamp updatedAt,
        String userDisplayName
) {
}

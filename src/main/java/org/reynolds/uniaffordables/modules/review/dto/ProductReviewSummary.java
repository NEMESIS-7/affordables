package org.reynolds.uniaffordables.modules.review.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductReviewSummary(
        UUID productId,
        BigDecimal averageRating,
        Long totalReviews,
        Long oneStarCount,
        Long twoStarCount,
        Long threeStarCount,
        Long fourStarCount,
        Long fiveStarCount
) {}
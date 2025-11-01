package org.reynolds.uniaffordables.modules.review.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SellerReviewSummary(
        UUID sellerId,
        BigDecimal averageRating,
        Long totalReviews,
        Long totalProducts,
        Long oneStarCount,
        Long twoStarCount,
        Long threeStarCount,
        Long fourStarCount,
        Long fiveStarCount
) {}
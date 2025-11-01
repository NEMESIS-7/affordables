package org.reynolds.uniaffordables.modules.review.dto;

import java.util.UUID;

public record ReviewDTO(
        UUID reviewID,
        String title,
        String comment,
        int rating
) {
}

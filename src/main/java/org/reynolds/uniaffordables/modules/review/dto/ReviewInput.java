package org.reynolds.uniaffordables.modules.review.dto;

public record ReviewInput(
        int rating,
        String title,
        String comment
) {
}
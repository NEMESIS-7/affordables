package org.reynolds.uniaffordables.modules.user.dto;

import java.util.UUID;

public record SellerDTO(
        UUID sellerID,
        String businessName,
        String ownerName
) {
}

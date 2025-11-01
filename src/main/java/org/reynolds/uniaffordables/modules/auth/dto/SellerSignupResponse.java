package org.reynolds.uniaffordables.modules.auth.dto;

import org.reynolds.uniaffordables.modules.payment.dto.PaymentResponse;
import org.reynolds.uniaffordables.modules.user.models.Sellers;

public record SellerSignupResponse(
        PaymentResponse paymentResponse,
        Sellers seller
) {
}

package org.reynolds.uniaffordables.modules.product.dto;

import org.reynolds.uniaffordables.modules.product.enums.Category;
import org.reynolds.uniaffordables.modules.product.enums.DeliveryType;
import org.reynolds.uniaffordables.modules.product.enums.PaymentMethod;
import org.reynolds.uniaffordables.modules.product.enums.SubCategory;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record UpdateProduct(
        UUID productId,
        Category category,
        DeliveryType deliveryType,
        PaymentMethod paymentMethod,
        String productDescription,
        String productName,
        BigDecimal productPrice,
        SubCategory subcategory,
        int amountInStock,
        Map<String, BigDecimal>addons
) {
}

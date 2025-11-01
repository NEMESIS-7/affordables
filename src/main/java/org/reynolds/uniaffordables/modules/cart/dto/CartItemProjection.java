package org.reynolds.uniaffordables.modules.cart.dto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public interface CartItemProjection {
    UUID getCartItemId();
    ProductProjection getProduct();
    int getQuantity();
    BigDecimal getPrice();
    Map<String, BigDecimal> getSelectedAddons();
}
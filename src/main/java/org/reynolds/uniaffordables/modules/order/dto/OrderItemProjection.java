package org.reynolds.uniaffordables.modules.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public interface OrderItemProjection {
    UUID getOrderItemId();
    UUID getProductId();
    String getProductName();
    BigDecimal getPrice();
    int getQuantity();
    BigDecimal getTotal();
    UUID getSellerId();
    UUID getOrderId();
    BigDecimal getOrderTotal();
    String getOrderStatus();
}
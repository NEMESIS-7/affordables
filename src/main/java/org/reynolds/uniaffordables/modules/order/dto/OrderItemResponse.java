package org.reynolds.uniaffordables.modules.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
    private UUID orderItemId;
    private ProductResponse product;
    private int quantity;
    private BigDecimal price;
    private BigDecimal total;
    private Map<String, BigDecimal> addons;
    private OrderResponse order;
}
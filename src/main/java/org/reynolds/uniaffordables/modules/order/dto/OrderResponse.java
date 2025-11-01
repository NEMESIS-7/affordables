package org.reynolds.uniaffordables.modules.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.order.enums.OrderStatus;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private UUID orderID;
    private UserResponse user;
    private BigDecimal totalPrice;
    private OrderStatus status;
    private Object shipping;
    private String reference;
}

package org.reynolds.uniaffordables.modules.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.order.enums.OrderStatus;
import org.reynolds.uniaffordables.modules.user.models.Sellers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BuyerOrderDTO {
    private UUID orderID;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private BigDecimal total;
    private String sellerBusinessName;
    private String sellerOwnerName;
    private UUID sellerID;
    private Sellers seller;

    public BuyerOrderDTO(UUID orderID, LocalDateTime createdAt, OrderStatus status, BigDecimal totalPrice,
                         String productName, int quantity, BigDecimal price, BigDecimal total,
                         String sellerBusinessName, String sellerOwnerName, UUID sellerID) {
        this.orderID = orderID;
        this.createdAt = createdAt;
        this.status = status;
        this.totalPrice = totalPrice;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.total = total;
        this.sellerBusinessName = sellerBusinessName;
        this.sellerOwnerName = sellerOwnerName;
        this.sellerID = sellerID;
    }
}

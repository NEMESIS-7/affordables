package org.reynolds.uniaffordables.modules.order.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.order.enums.OrderStatus;
import org.reynolds.uniaffordables.modules.user.models.Users;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerOrderDTO {
    private String ownerName;
    private String businessName;
    private UUID orderId;
    private LocalDateTime orderDate;
    private OrderStatus orderStatus;
    private BigDecimal totalPrice;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private BigDecimal total;
    @JsonIgnore
    private UUID userId;
    private Users user;
    @JsonIgnore
    private UUID productId;
    private List<String> images;


    public SellerOrderDTO(String ownerName,
                          String businessName,
                          UUID orderId,
                          LocalDateTime orderDate,
                          OrderStatus orderStatus,
                          BigDecimal totalPrice,
                          String productName,
                          int quantity,
                          BigDecimal price,
                          BigDecimal total,
                          UUID userId,
                          UUID productId) {
        this.ownerName = ownerName;
        this.businessName = businessName;
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
        this.totalPrice = totalPrice;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.total = total;
        this.userId = userId;
        this.productId = productId;
    }
}

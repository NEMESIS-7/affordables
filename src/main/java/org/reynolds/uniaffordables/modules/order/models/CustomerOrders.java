package org.reynolds.uniaffordables.modules.order.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.order.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(
        name = "customer_orders",
        indexes = {
                @Index(name = "idx_order_user", columnList = "user_id"),
                @Index(name = "idx_order_status", columnList = "status"),
                @Index(name = "idx_order_created", columnList = "created_at")
        }
)
public class CustomerOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID orderID;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "payment_id")
    private UUID paymentId;

    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDateTime createdAt;

    private String reference;
}
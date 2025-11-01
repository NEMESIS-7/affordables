package org.reynolds.uniaffordables.modules.order.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.order.enums.PaymentMethod;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(
        name = "payment",
        indexes = {
                @Index(name = "idx_payment_order", columnList = "order_id")
        }
)
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID paymentId;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    private Double amount;

    private LocalDateTime paymentDate;
}
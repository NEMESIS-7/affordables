package org.reynolds.uniaffordables.modules.order.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.product.models.Product;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Entity
@Getter
@Setter
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID orderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrders customerOrders;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private int quantity;

    private BigDecimal price;

    private BigDecimal total;

    @ElementCollection
    @CollectionTable(name = "order_item_addons", joinColumns = @JoinColumn(name = "order_item_id"))
    @MapKeyColumn(name = "addon_name")
    private Map<String, BigDecimal> addons;
}
package org.reynolds.uniaffordables.modules.product.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import org.reynolds.uniaffordables.modules.product.enums.Category;
import org.reynolds.uniaffordables.modules.product.enums.DeliveryType;
import org.reynolds.uniaffordables.modules.product.enums.PaymentMethod;
import org.reynolds.uniaffordables.modules.product.enums.SubCategory;
import org.reynolds.uniaffordables.modules.product.util.AddonsConverter;
import org.reynolds.uniaffordables.modules.product.util.StringListConverter;
import org.reynolds.uniaffordables.modules.user.models.Sellers;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(
        name = "product",
        indexes = {
                @Index(name = "idx_product_id", columnList = "productId"),
                @Index(name = "idx_product_category", columnList = "category"),
                @Index(name = "idx_product_subcategory", columnList = "subcategory"),
                @Index(name = "idx_product_availability", columnList = "product_availability")
        }
)
public class Product implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID productId;

    @Column(nullable = false)
    private String productName;

    private BigDecimal productPrice;

    @Enumerated(EnumType.STRING)
    private Category category;

    @Enumerated(EnumType.STRING)
    private SubCategory subcategory;

    private int amountInStock;

    @JdbcTypeCode(SqlTypes.JSON)
    @Convert(attributeName = "addOnPrices", converter = AddonsConverter.class)
    private Map<String, BigDecimal> adOnsPrices = new HashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Convert(attributeName = "media", converter = StringListConverter.class)
    private List<String> media = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private Sellers seller;

    @Column(columnDefinition = "TEXT")
    private String productDescription;

    private String promoCodes;

    private int amountSold;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private DeliveryType deliveryType;

    @CreationTimestamp
    private Timestamp productCreationDate;

    @UpdateTimestamp
    private Timestamp productUpdateDate;

    @Column(name = "product_availability")
    private boolean available;

}
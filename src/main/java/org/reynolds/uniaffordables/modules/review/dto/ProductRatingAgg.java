package org.reynolds.uniaffordables.modules.review.dto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.product.models.Product;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "product_rating_agg")
@NoArgsConstructor
@AllArgsConstructor
public class ProductRatingAgg {
    @Id
    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "product_id", foreignKey = @ForeignKey(name = "fk_product_rating_agg_product"))
    private Product product;

    @Column(name = "rating_count", nullable = false)
    private int ratingCount = 0;

    @Column(name = "rating_sum", nullable = false)
    private int ratingSum = 0;

    @Column(name = "avg_rating", insertable = false, updatable = false)
    private BigDecimal avgRating;
}
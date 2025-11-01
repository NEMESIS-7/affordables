package org.reynolds.uniaffordables.modules.review.dto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.reynolds.uniaffordables.modules.user.models.Sellers;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SellerRatingAgg {
    @Id
    @Column(name = "seller_id", nullable = false)
    private UUID sellerId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "seller_id", foreignKey = @ForeignKey(name = "fk_seller_rating_agg_seller"))
    private Sellers seller;

    @Column(name = "rating_count", nullable = false)
    private int ratingCount = 0;

    @Column(name = "rating_sum", nullable = false)
    private int ratingSum = 0;

    @Column(name = "avg_rating", insertable = false, updatable = false)
    private BigDecimal avgRating;
}

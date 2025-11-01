package org.reynolds.uniaffordables.modules.review.repo;

import org.reynolds.uniaffordables.modules.review.dto.ProductRatingAgg;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductRatingAggRepository extends JpaRepository<ProductRatingAgg, UUID> {
    Optional<ProductRatingAgg> findByProductId(UUID productId);

    void deleteByProductId(UUID productId);
}

package org.reynolds.uniaffordables.modules.review.repo;

import org.reynolds.uniaffordables.modules.review.dto.SellerRatingAgg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SellerRatingAggRepository extends JpaRepository<SellerRatingAgg, UUID> {
    Optional<SellerRatingAgg> findBySellerId(UUID sellerId);

    void deleteBySellerId(UUID sellerId);
}

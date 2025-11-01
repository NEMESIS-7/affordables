package org.reynolds.uniaffordables.modules.review.repo;

import org.reynolds.uniaffordables.modules.review.dto.ReviewDTO;
import org.reynolds.uniaffordables.modules.review.models.Reviews;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Reviews, UUID> {
    @Query("select r from Reviews r where r.user.userId = :userId and r.product.productId = :productToReview")
    Optional<Reviews> findByUserAndProduct(UUID userId, UUID productToReview);

    @Query("select r from Reviews r where r.user.userId = :userId")
    Page<Reviews> findByUserId(UUID userId, Pageable pageable);

    @Query("""
            SELECT new org.reynolds.uniaffordables.modules.review.dto.ReviewDTO(
                r.reviewID, r.title, r.comment, r.rating
            )
            FROM Reviews r
            WHERE r.product.productId = :productId
            """)
    List<ReviewDTO> findReviewDTOsByProductId(UUID productId);
}

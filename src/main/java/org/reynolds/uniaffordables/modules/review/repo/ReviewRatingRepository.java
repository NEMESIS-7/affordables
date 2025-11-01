package org.reynolds.uniaffordables.modules.review.repo;

import io.lettuce.core.dynamic.annotation.Param;
import jakarta.transaction.Transactional;
import org.reynolds.uniaffordables.modules.review.dto.ProductRatingAgg;
import org.reynolds.uniaffordables.modules.review.dto.SellerRatingAgg;
import org.reynolds.uniaffordables.modules.review.models.Reviews;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRatingRepository extends JpaRepository<Reviews, UUID> {
    @Query("select r from Reviews r where r.user.userId = :userId and r.product.productId = :productToReview")
    Optional<Reviews> findByUserAndProduct(UUID userId, UUID productToReview);

    // Find reviews by product with status and pagination
    @Query("SELECT r FROM Reviews r WHERE r.product.productId = :productId")
    Page<Reviews> findByProductIdAndStatus(@Param("productId") UUID productId,
                                           Pageable pageable);

    // Find reviews by user with pagination
    @Query("SELECT r FROM Reviews r WHERE r.user.userId = :userId ORDER BY r.createdAt DESC")
    Page<Reviews> findByUserId(@Param("userId") UUID userId, Pageable pageable);

    // Find reviews by seller with pagination
    @Query("SELECT r FROM Reviews r WHERE r.product.seller.sellerId = :sellerId")
    Page<Reviews> findBySellerIdAndStatus(@Param("sellerId") UUID sellerId,
                                          Pageable pageable);

    // Find reviews by product and rating
    @Query("SELECT r FROM Reviews r WHERE r.product.productId = :productId AND r.rating = :rating")
    Page<Reviews> findByProductIdAndRatingAndStatus(@Param("productId") UUID productId,
                                                    @Param("rating") int rating,
                                                    Pageable pageable);

    // Search reviews by keyword in title or comment for a specific product
    @Query("SELECT r FROM Reviews r WHERE r.product.productId = :productId AND r.status = :status AND (LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.comment) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY r.createdAt DESC")
    Page<Reviews> findByProductIdAndKeywordAndStatus(@Param("productId") UUID productId,
                                                     @Param("keyword") String keyword,
                                                     Pageable pageable);

    // Search reviews by keyword in title or comment across all products
    @Query("SELECT r FROM Reviews r WHERE r.status = :status AND (LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.comment) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY r.createdAt DESC")
    Page<Reviews> findByKeywordAndStatus(@Param("keyword") String keyword,
                                         Pageable pageable);

    // Get product review statistics using native query for better performance
    @Query(value = """
            SELECT 
                COALESCE(AVG(CAST(r.rating AS DECIMAL(3,2))), 0) as average_rating,
                COUNT(*) as total_reviews,
                SUM(CASE WHEN r.rating = 1 THEN 1 ELSE 0 END) as one_star_count,
                SUM(CASE WHEN r.rating = 2 THEN 1 ELSE 0 END) as two_star_count,
                SUM(CASE WHEN r.rating = 3 THEN 1 ELSE 0 END) as three_star_count,
                SUM(CASE WHEN r.rating = 4 THEN 1 ELSE 0 END) as four_star_count,
                SUM(CASE WHEN r.rating = 5 THEN 1 ELSE 0 END) as five_star_count
            FROM reviews r 
            INNER JOIN product p ON r.product_id = p.product_id
            WHERE p.product_id = :productId
            """, nativeQuery = true)
    List<Object[]> getProductReviewStats(@Param("productId") UUID productId);

    // Get seller review statistics using native query
    @Query(value = """
             SELECT
                r.seller_id,
                CASE
                    WHEN COUNT(*) = 0 THEN 0
                    ELSE ROUND(
                        CAST(
                            SUM(CASE WHEN r.rating = 1 THEN 1 ELSE 0 END) * 1 +
                            SUM(CASE WHEN r.rating = 2 THEN 1 ELSE 0 END) * 2 +
                            SUM(CASE WHEN r.rating = 3 THEN 1 ELSE 0 END) * 3 +
                            SUM(CASE WHEN r.rating = 4 THEN 1 ELSE 0 END) * 4 +
                            SUM(CASE WHEN r.rating = 5 THEN 1 ELSE 0 END) * 5
                            AS DECIMAL(10,2)
                        ) / COUNT(*), 2
                    )
                END as weighted_average_rating,
                COUNT(*) as total_reviews,
                COUNT(DISTINCT r.product_id) as total_products,
                SUM(CASE WHEN r.rating = 1 THEN 1 ELSE 0 END) as one_star_count,
                SUM(CASE WHEN r.rating = 2 THEN 1 ELSE 0 END) as two_star_count,
                SUM(CASE WHEN r.rating = 3 THEN 1 ELSE 0 END) as three_star_count,
                SUM(CASE WHEN r.rating = 4 THEN 1 ELSE 0 END) as four_star_count,
                SUM(CASE WHEN r.rating = 5 THEN 1 ELSE 0 END) as five_star_count
            FROM reviews r
            where r.seller_id = :sellerId
            GROUP BY r.seller_id;
            """, nativeQuery = true)
    List<Object[]> getSellerReviewStats(@Param("sellerId") UUID sellerId);


    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO product_rating_agg (product_id, rating_count, rating_sum) 
            VALUES (:productId, :ratingCount, :ratingSum)
            ON CONFLICT (product_id) 
            DO UPDATE SET 
                rating_count = :ratingCount,
                rating_sum = :ratingSum
            """, nativeQuery = true)
    void updateProductRatings(@Param("productId") UUID productId,
                              @Param("ratingCount") int ratingCount,
                              @Param("ratingSum") int ratingSum);

    @Query("SELECT p FROM ProductRatingAgg p WHERE p.productId = :productId")
    Optional<ProductRatingAgg> findByProductId(@Param("productId") UUID productId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ProductRatingAgg p WHERE p.productId = :productId")
    void deleteByProductId(@Param("productId") UUID productId);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO seller_rating_agg (seller_id, rating_count, rating_sum) 
        VALUES (:sellerId, :ratingCount, :ratingSum)
        ON CONFLICT (seller_id) 
        DO UPDATE SET 
            rating_count = :ratingCount,
            rating_sum = :ratingSum
        """, nativeQuery = true)
    void updateSellerRatings(@Param("sellerId") UUID sellerId,
                             @Param("ratingCount") int ratingCount,
                             @Param("ratingSum") int ratingSum);

    @Query("SELECT s FROM SellerRatingAgg s WHERE s.sellerId = :sellerId")
    Optional<SellerRatingAgg> findBySellerId(@Param("sellerId") UUID sellerId);

    @Modifying
    @Transactional
    @Query("DELETE FROM SellerRatingAgg s WHERE s.sellerId = :sellerId")
    void deleteBySellerId(@Param("sellerId") UUID sellerId);
}

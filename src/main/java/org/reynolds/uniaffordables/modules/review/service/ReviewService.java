package org.reynolds.uniaffordables.modules.review.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.reynolds.uniaffordables.modules.config.JWTService;
import org.reynolds.uniaffordables.modules.product.exceptions.ProductNotFound;
import org.reynolds.uniaffordables.modules.product.models.Product;
import org.reynolds.uniaffordables.modules.product.repo.ProductRepository;
import org.reynolds.uniaffordables.modules.review.dto.ProductReviewSummary;
import org.reynolds.uniaffordables.modules.review.dto.ReviewInput;
import org.reynolds.uniaffordables.modules.review.dto.ReviewView;
import org.reynolds.uniaffordables.modules.review.dto.SellerReviewSummary;
import org.reynolds.uniaffordables.modules.review.enums.ReviewStatus;
import org.reynolds.uniaffordables.modules.review.exceptions.InvalidRating;
import org.reynolds.uniaffordables.modules.review.exceptions.ReviewNotFound;
import org.reynolds.uniaffordables.modules.review.models.Reviews;
import org.reynolds.uniaffordables.modules.review.repo.ReviewRatingRepository;
import org.reynolds.uniaffordables.modules.review.repo.ReviewRepository;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class ReviewService {
    private final ReviewRatingRepository reviewRatingRepository;
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final JWTService jwtService;
    private final UserRepository userRepository;

    public ReviewService(ReviewRatingRepository reviewRatingRepository,
                               ProductRepository productRepository,
                               ReviewRepository reviewRepository,
                               JWTService jwtService,
                               UserRepository userRepository) {
        this.reviewRatingRepository = reviewRatingRepository;
        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    private UUID getUserId(HttpServletRequest request){
        return jwtService.getUserId(request);
    }

    @Transactional
    public ReviewView updateProductReview(UUID productId, ReviewInput input, HttpServletRequest request){
        UUID userId = getUserId(request);
        Users reviewingUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with ID: " + userId + " not found."));

        Product productToReview = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFound("Product with ID: " + productId + " not found."));

        if(input.rating() < 1 || input.rating() > 5){
            throw new InvalidRating("Your rating must be in between 1 and 5");
        }

        Optional<Reviews> userReviews = reviewRepository.findByUserAndProduct(userId, productToReview.getProductId());

        Reviews savedReview;

        if(userReviews.isEmpty()){
            // Create new review
            Reviews newReview = new Reviews();
            newReview.setUser(reviewingUser);
            newReview.setProduct(productToReview);
            newReview.setRating(input.rating());
            newReview.setTitle(input.title());
            newReview.setComment(input.comment());
            newReview.setStatus(ReviewStatus.PENDING);
            newReview.setCreatedAt(Timestamp.from(Instant.now()));
            newReview.setUpdatedAt(Timestamp.from(Instant.now()));
            newReview.setSeller(productToReview.getSeller());
            savedReview = reviewRepository.save(newReview);
        } else {
            // Update existing review
            Reviews updateReview = userReviews.get();
            updateReview.setRating(input.rating());
            updateReview.setTitle(input.title());
            updateReview.setComment(input.comment());
            updateReview.setStatus(ReviewStatus.PENDING);
            updateReview.setUpdatedAt(Timestamp.from(Instant.now()));

            savedReview = reviewRepository.save(updateReview);
        }

        // Update aggregated ratings (assuming these methods exist)
        updateProductRatingAggregates(productId);
        updateSellerRatingAggregates(productToReview.getSeller().getSellerId());

        // Convert to ReviewView and return
        return convertToReviewView(savedReview);
    }

    private void updateProductRatingAggregates(UUID productId) {
        try {
            // Calculate aggregated ratings for the product
            List<Object[]> stats = reviewRatingRepository.getProductReviewStats(productId);

            if (stats != null || !stats.isEmpty()) {
                Object[] result = stats.get(0);
                BigDecimal avgRating = (BigDecimal) result[0];
                Long totalReviews = (Long) result[1];

                // Calculate rating sum from average and count
                int ratingSum = avgRating.multiply(BigDecimal.valueOf(totalReviews)).intValue();

                // Update or create product rating aggregate record
                reviewRatingRepository.updateProductRatings(
                        productId,
                        totalReviews.intValue(),
                        ratingSum
                );
            } else {
                // No reviews exist, set all values to zero
                reviewRatingRepository.updateProductRatings(productId, 0, 0);
            }
        } catch (Exception e) {
            // Log error but don't fail the main operation
            log.error("Failed to update product rating aggregates for productId: {}", productId, e);
        }
    }

    private void updateSellerRatingAggregates(UUID sellerId) {
        try {
            // Get seller review statistics
            List<Object[]> statsList = reviewRatingRepository.getSellerReviewStats(sellerId);

            if (statsList != null && !statsList.isEmpty()) {
                Object[] stats = statsList.get(0);

                BigDecimal avgRating = stats[0] != null ? (BigDecimal) stats[0] : BigDecimal.ZERO;
                Long totalReviews = ((Number) stats[1]).longValue();

                // Calculate rating sum from average and count
                int ratingSum = avgRating.multiply(BigDecimal.valueOf(totalReviews)).intValue();

                // Update or create seller rating aggregate record
                reviewRatingRepository.updateSellerRatings(
                        sellerId,
                        totalReviews.intValue(),
                        ratingSum
                );
            } else {
                // No reviews exist for this seller, set all values to zero
                reviewRatingRepository.updateSellerRatings(sellerId, 0, 0);
            }
        } catch (Exception e) {
            // Log error but don't fail the main operation
            log.error("Failed to update seller rating aggregates for sellerId: {}", sellerId, e);
        }
    }

    private ReviewView convertToReviewView(Reviews review) {
        return new ReviewView(
                review.getReviewID(),
                review.getUser().getUserId(),
                review.getProduct().getProductId(),
                review.getProduct().getSeller().getSellerId(),
                BigDecimal.valueOf(review.getRating()),
                review.getTitle(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                review.getUser().getEmail()
        );
    }

    /**
     * Get all reviews for a product with pagination
     */
    public Page<ReviewView> getProductReviews(UUID productId, Pageable pageable) {
        // Verify product exists
        productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFound("Product with ID: " + productId + " not found."));

        Page<Reviews> reviews = reviewRatingRepository.findByProductIdAndStatus(productId, pageable);
        return reviews.map(this::convertToReviewView);
    }

    /**
     * Get product review summary with rating statistics
     */
    public ProductReviewSummary getProductReviewSummary(UUID productId) {
        // Verify product exists
        productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFound("Product with ID: " + productId + " not found."));

        // Get review statistics using a single query
        List<Object[]> stats = reviewRatingRepository.getProductReviewStats(productId);

        if (stats == null || stats.isEmpty()) {
            return new ProductReviewSummary(
                    productId, BigDecimal.ZERO, 0L,
                    0L, 0L, 0L, 0L, 0L
            );
        }

        Object[] result = stats.get(0);

        BigDecimal averageRating   = result[0] != null ? (BigDecimal) result[0] : BigDecimal.ZERO;
        long totalReviews          = ((Number) result[1]).longValue();
        long oneStarCount          = ((Number) result[2]).longValue();
        long twoStarCount          = ((Number) result[3]).longValue();
        long threeStarCount        = ((Number) result[4]).longValue();
        long fourStarCount         = ((Number) result[5]).longValue();
        long fiveStarCount         = ((Number) result[6]).longValue();

        return new ProductReviewSummary(
                productId,
                averageRating,
                totalReviews,
                oneStarCount,
                twoStarCount,
                threeStarCount,
                fourStarCount,
                fiveStarCount
        );
    }

    /**
     * Get current user's review for a product
     */
    public ReviewView getUserProductReview(UUID productId, HttpServletRequest request) {
        UUID userId = getUserId(request);

        // Verify product exists
        productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFound("Product with ID: " + productId + " not found."));

        Optional<Reviews> review = reviewRatingRepository.findByUserAndProduct(userId, productId);

        if (review.isEmpty()) {
            throw new ReviewNotFound("No review found for user and product");
        }

        return convertToReviewView(review.get());
    }

    /**
     * Delete user's review for a product
     */
    @Transactional
    public void deleteUserProductReview(UUID productId, HttpServletRequest request) {
        UUID userId = getUserId(request);

        Optional<Reviews> review = reviewRatingRepository.findByUserAndProduct(userId, productId);

        if (review.isEmpty()) {
            throw new ReviewNotFound("No review found for user and product");
        }

        reviewRatingRepository.delete(review.get());

        // Update aggregates after deletion
        updateProductRatingAggregates(productId);
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            updateSellerRatingAggregates(product.getSeller().getSellerId());
        }
    }

    /**
     * Get all reviews by current user
     */
    public Page<ReviewView> getUserReviews(HttpServletRequest request, Pageable pageable) {
        UUID userId = getUserId(request);

        Page<Reviews> reviews = reviewRatingRepository.findByUserId(userId, pageable);
        return reviews.map(this::convertToReviewView);
    }

    /**
     * Get all reviews for a seller's products
     */
    public Page<ReviewView> getSellerReviews(UUID sellerId, Pageable pageable) {
        Page<Reviews> reviews = reviewRatingRepository.findBySellerIdAndStatus(sellerId, pageable);
        return reviews.map(this::convertToReviewView);
    }

    /**
     * Get seller review summary
     */
    public SellerReviewSummary getSellerReviewSummary(UUID sellerId) {
        List<Object[]> resultList = reviewRatingRepository.getSellerReviewStats(sellerId);

        if (resultList == null || resultList.isEmpty()) {
            return new SellerReviewSummary(
                    sellerId, BigDecimal.ZERO, 0L, 0L,
                    0L, 0L, 0L, 0L, 0L
            );
        }

        Object[] result = resultList.get(0);
//        System.out.println(Arrays.toString(result));

        BigDecimal averageRating   = result[1] != null ? (BigDecimal) result[1] : BigDecimal.ZERO;
        long totalReviews          = ((Number) result[2]).longValue();
        long totalProducts         = ((Number) result[3]).longValue();
        long oneStarCount          = ((Number) result[4]).longValue();
        long twoStarCount          = ((Number) result[5]).longValue();
        long threeStarCount        = ((Number) result[6]).longValue();
        long fourStarCount         = ((Number) result[7]).longValue();
        long fiveStarCount         = ((Number) result[8]).longValue();

        return new SellerReviewSummary(
                sellerId,
                averageRating,
                totalReviews,
                totalProducts,
                oneStarCount,
                twoStarCount,
                threeStarCount,
                fourStarCount,
                fiveStarCount
        );
    }

    /**
     * Get product reviews filtered by rating
     */
    public Page<ReviewView> getProductReviewsByRating(UUID productId, int rating, Pageable pageable) {
        if (rating < 1 || rating > 5) {
            throw new InvalidRating("Rating must be between 1 and 5");
        }

        // Verify product exists
        productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFound("Product with ID: " + productId + " not found."));

        Page<Reviews> reviews = reviewRatingRepository.findByProductIdAndRatingAndStatus(
                productId, rating, pageable);
        return reviews.map(this::convertToReviewView);
    }

    /**
     * Search reviews by keyword
     */
    public Page<ReviewView> searchReviews(String keyword, UUID productId, Pageable pageable) {
        Page<Reviews> reviews;

        if (productId != null) {
            // Search within a specific product
            reviews = reviewRatingRepository.findByProductIdAndKeywordAndStatus(
                    productId, keyword, pageable);
        } else {
            // Search across all reviews
            reviews = reviewRatingRepository.findByKeywordAndStatus(keyword, pageable);
        }

        return reviews.map(this::convertToReviewView);
    }
}

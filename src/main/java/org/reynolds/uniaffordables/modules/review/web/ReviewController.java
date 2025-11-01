package org.reynolds.uniaffordables.modules.review.web;

import jakarta.servlet.http.HttpServletRequest;
import org.reynolds.uniaffordables.modules.review.dto.ProductReviewSummary;
import org.reynolds.uniaffordables.modules.review.dto.ReviewInput;
import org.reynolds.uniaffordables.modules.review.dto.ReviewView;
import org.reynolds.uniaffordables.modules.review.dto.SellerReviewSummary;
import org.reynolds.uniaffordables.modules.review.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewRatingService;

    public ReviewController(ReviewService reviewRatingService) {
        this.reviewRatingService = reviewRatingService;
    }

    /**
     * Create or update a product review
     * POST /api/v1/reviews/products/{productId}
     */
    @PostMapping("/products/{productId}")
    public ResponseEntity<?> createOrUpdateProductReview(
            @PathVariable UUID productId,
            @RequestBody ReviewInput reviewInput,
            HttpServletRequest request) {

        ReviewView review = reviewRatingService.updateProductReview(productId, reviewInput, request);
        return new ResponseEntity<>(review, HttpStatus.OK);
    }

    /**
     * Get all reviews for a product with pagination
     * GET /api/v1/reviews/products/{productId}
     */
    @GetMapping("/products/{productId}")
    public ResponseEntity<?> getProductReviews(
            @PathVariable UUID productId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        Page<ReviewView> reviews = reviewRatingService.getProductReviews(productId, pageable);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    /**
     * Get product review summary (average rating, total reviews, rating distribution)
     * GET /api/v1/reviews/products/{productId}/summary
     */
    @GetMapping("/products/{productId}/summary")
    public ResponseEntity<?> getProductReviewSummary(@PathVariable UUID productId) {
        ProductReviewSummary summary = reviewRatingService.getProductReviewSummary(productId);
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }

    /**
     * Get current user's review for a product
     * GET /api/v1/reviews/products/{productId}/my-review
     */
    @GetMapping("/products/{productId}/my-review")
    public ResponseEntity<?> getMyProductReview(
            @PathVariable UUID productId,
            HttpServletRequest request) {

        ReviewView review = reviewRatingService.getUserProductReview(productId, request);
        return new ResponseEntity<>(review, HttpStatus.OK);
    }

    /**
     * Delete user's review for a product
     * DELETE /api/v1/reviews/products/{productId}/my-review
     */
    @DeleteMapping("/products/{productId}/my-review")
    public ResponseEntity<?> deleteMyProductReview(
            @PathVariable UUID productId,
            HttpServletRequest request) {

        reviewRatingService.deleteUserProductReview(productId, request);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get all reviews by current user with pagination
     * GET /api/v1/reviews/my-reviews
     */
    @GetMapping("/my-reviews")
    public ResponseEntity<?> getMyReviews(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
            HttpServletRequest request) {

        Page<ReviewView> reviews = reviewRatingService.getUserReviews(request, pageable);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    /**
     * Get all reviews for a seller's products with pagination
     * GET /api/v1/reviews/sellers/{sellerId}
     */
    @GetMapping("/sellers/{sellerId}")
    public ResponseEntity<?> getSellerReviews(
            @PathVariable UUID sellerId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        Page<ReviewView> reviews = reviewRatingService.getSellerReviews(sellerId, pageable);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    /**
     * Get seller review summary (average rating, total reviews across all products)
     * GET /api/v1/reviews/sellers/{sellerId}/summary
     */
    @GetMapping("/sellers/{sellerId}/summary")
    public ResponseEntity<?> getSellerReviewSummary(@PathVariable UUID sellerId) {
        SellerReviewSummary summary = reviewRatingService.getSellerReviewSummary(sellerId);
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }

    /**
     * Get reviews by rating for a product
     * GET /api/v1/reviews/products/{productId}/rating/{rating}
     */
    @GetMapping("/products/{productId}/rating/{rating}")
    public ResponseEntity<?> getProductReviewsByRating(
            @PathVariable UUID productId,
            @PathVariable int rating,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        Page<ReviewView> reviews = reviewRatingService.getProductReviewsByRating(productId, rating, pageable);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    /**
     * Search reviews by keyword in title or comment
     * GET /api/v1/reviews/search?q={keyword}
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchReviews(
            @RequestParam("q") String keyword,
            @RequestParam(value = "productId", required = false) UUID productId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        Page<ReviewView> reviews = reviewRatingService.searchReviews(keyword, productId, pageable);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }
}

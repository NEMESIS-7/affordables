package org.reynolds.uniaffordables.modules.product.repo;

import org.reynolds.uniaffordables.modules.product.dto.ProductDTO;
import org.reynolds.uniaffordables.modules.product.enums.Category;
import org.reynolds.uniaffordables.modules.product.enums.SubCategory;
import org.reynolds.uniaffordables.modules.product.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    @Query("""
            SELECT new org.reynolds.uniaffordables.modules.product.dto.ProductDTO(
                p.productId,
                p.productName,
                p.productDescription,
                p.productPrice,
                p.amountInStock,
                p.media,
                p.adOnsPrices,
                p.category,
                p.subcategory,
                new org.reynolds.uniaffordables.modules.user.dto.SellerDTO(
                    s.sellerId,
                    s.businessName,
                    s.ownerName
                )
            )
            FROM Product p
            JOIN p.seller s
            WHERE p.category = :category
            AND p.available = true
            """)
    Page<Product> findByCategory(Category category, Pageable pageable);

    @Query("select p from Product p where p.productId = :productId")
    Optional<Product> findById(UUID productId);

    @Query("""
            SELECT new org.reynolds.uniaffordables.modules.product.dto.ProductDTO(
                p.productId, p.productName, p.productDescription, p.productPrice,
                p.amountInStock, p.media, p.adOnsPrices, p.category, p.subcategory,
                new org.reynolds.uniaffordables.modules.user.dto.SellerDTO(s.sellerId, s.businessName, s.ownerName)
            )
            FROM Product p
            JOIN p.seller s
            WHERE p.productId = :productId
            AND p.available = true
            """)
    Optional<ProductDTO> findByProductId(UUID productId);

    @Query("""
            SELECT new org.reynolds.uniaffordables.modules.product.dto.ProductDTO(
                p.productId,
                p.productName,
                p.productDescription,
                p.productPrice,
                p.amountInStock,
                p.media,
                p.adOnsPrices,
                p.category,
                p.subcategory,
                new org.reynolds.uniaffordables.modules.user.dto.SellerDTO(
                    s.sellerId,
                    s.businessName,
                    s.ownerName
                )
            )
            FROM Product p
            JOIN p.seller s
            WHERE p.seller.sellerId = :sellerId
            AND p.available = true
            """)
    Page<ProductDTO> findBySellerId(UUID sellerId, Pageable pageable);

    @Query("""
            SELECT new org.reynolds.uniaffordables.modules.product.dto.ProductDTO(
                p.productId,
                p.productName,
                p.productDescription,
                p.productPrice,
                p.amountInStock,
                p.media,
                p.adOnsPrices,
                p.category,
                p.subcategory,
                new org.reynolds.uniaffordables.modules.user.dto.SellerDTO(
                    s.sellerId,
                    s.businessName,
                    s.ownerName
                )
            )
            FROM Product p
            JOIN p.seller s
            WHERE p.subcategory = :subacategory
            AND p.available = true
            """)
    Page<Product> findBySubcategory(SubCategory subcategory, Pageable pageable);

    @Query("""
            SELECT new org.reynolds.uniaffordables.modules.product.dto.ProductDTO(
                p.productId, p.productName, p.productDescription, p.productPrice,
                p.amountInStock, p.media, p.adOnsPrices, p.category, p.subcategory,
                new org.reynolds.uniaffordables.modules.user.dto.SellerDTO(s.sellerId, s.businessName, s.ownerName)
            )
            FROM Product p
            JOIN p.seller s
            WHERE p.available = true
            """)
    Page<ProductDTO> getAllProducts(Pageable pageable);

//    List<Product> findAllByProductIdIn(List<UUID> ids);
//
    List<Product> findAllByProductIdIn(List<UUID> productIds);

    @Modifying
    @Query("UPDATE Product p SET p.amountSold = p.amountSold + :quantity WHERE p.productId = :productId")
    void incrementAmountSold(@Param("productId") UUID productId, @Param("quantity") int quantity);

    @Modifying
    @Query("UPDATE Product p SET p.amountInStock = p.amountInStock - :quantity WHERE p.productId = :productId")
    void decrementStock(@Param("productId") UUID productId, @Param("quantity") int quantity);
}

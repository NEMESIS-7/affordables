package org.reynolds.uniaffordables.modules.cart.repo;

import org.reynolds.uniaffordables.modules.cart.dto.CartItemProjection;
import org.reynolds.uniaffordables.modules.cart.models.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, UUID> {


    List<CartItem> findByCartId(UUID cartId);

    /**
     * Find a specific cart item by cart and product
     */
    Optional<CartItem> findByCartIdAndProductId(UUID cart, UUID product);

    /**
     * Delete all cart items for a specific cart
     */
    void deleteByCartId(UUID cartId);

    /**
     * Find cart item projections by cart ID
     */
    @Query("SELECT ci FROM CartItem ci WHERE ci.cartId = :cartId")
    List<CartItemProjection> findCartItemsByCartId(@Param("cartId") UUID cartId);

    /**
     * Alternative: Find cart items by user ID through cart relationship
     */
//    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.user.userId = :userId")
//    List<CartItemProjection> findCartItemsByUserId(@Param("userId") UUID userId);

    @Query("SELECT ci.selectedAddons FROM CartItem ci WHERE ci.cartItemId = :cartItemId")
    Map<String, BigDecimal> getSelectedAddons(@Param("cartItemId") UUID cartItemId);
}

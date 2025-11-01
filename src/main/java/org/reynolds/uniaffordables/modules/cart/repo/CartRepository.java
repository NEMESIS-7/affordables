package org.reynolds.uniaffordables.modules.cart.repo;

import org.reynolds.uniaffordables.modules.cart.models.Cart;
import org.reynolds.uniaffordables.modules.cart.models.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {
    boolean existsByUserId(UUID userId);

    @Query("SELECT c FROM Cart c WHERE c.userId = :userId")
    Optional<Cart> findByUserId(@Param("userId") UUID userId);

    @Query("SELECT ci FROM CartItem ci WHERE ci.cartId = :cartId")
    List<CartItem> findCartItemsByCartId(@Param("cartId") UUID cartId);

    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.cartId = :cartId")
    void clearCartItems(@Param("cartId") UUID cartId);
}

package org.reynolds.uniaffordables.modules.cart.service;

import org.reynolds.uniaffordables.modules.cart.dto.AddOrRemoveFromCartRequest;
import org.reynolds.uniaffordables.modules.cart.models.CartItem;

import java.util.List;
import java.util.UUID;

public interface ICartService {
    List<CartItem> addItemToCart(AddOrRemoveFromCartRequest request, UUID userID);
    void removeItemFromCart(AddOrRemoveFromCartRequest request, UUID userID);
    void clearCart(UUID userId);
    List<CartItem> fetchCartItems(UUID userId);
}

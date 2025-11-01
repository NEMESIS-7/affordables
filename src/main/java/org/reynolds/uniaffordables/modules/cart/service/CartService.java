package org.reynolds.uniaffordables.modules.cart.service;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.reynolds.uniaffordables.modules.cart.dto.AddOrRemoveFromCartRequest;
import org.reynolds.uniaffordables.modules.cart.dto.CartItemProjection;
import org.reynolds.uniaffordables.modules.cart.models.Cart;
import org.reynolds.uniaffordables.modules.cart.models.CartItem;
import org.reynolds.uniaffordables.modules.cart.repo.CartItemRepository;
import org.reynolds.uniaffordables.modules.cart.repo.CartRepository;
import org.reynolds.uniaffordables.modules.product.exceptions.ProductNotFound;
import org.reynolds.uniaffordables.modules.product.models.Product;
import org.reynolds.uniaffordables.modules.product.repo.ProductRepository;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class CartService implements ICartService {
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CartService(UserRepository userRepository,
                       ProductRepository productRepository,
                       CartRepository cartRepository,
                       CartItemRepository cartItemRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    @Transactional
    public List<CartItem> addItemToCart(AddOrRemoveFromCartRequest request, UUID userID) {
        Users user = userRepository.findById(userID)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));

        Cart cart = cartRepository.findByUserId(user.getUserId())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(user.getUserId());
                    return cartRepository.save(newCart);
                });

        Product product = productRepository.findById(request.getProductID())
                .orElseThrow(() -> new ProductNotFound("Product Not Found"));

        if (!product.isAvailable()) {
            throw new ProductNotFound("The product is not available for sale");
        }

        Optional<CartItem> existingItem = cartItemRepository
                .findByCartIdAndProductId(cart.getCartId(), product.getProductId());

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            item.setPrice(product.getProductPrice()
                    .multiply(new BigDecimal(item.getQuantity())));
            cartItemRepository.save(item);
        } else {
            CartItem newItem = CartItem.builder()
                    .cartId(cart.getCartId())
                    .productId(product.getProductId())
                    .quantity(request.getQuantity())
                    .price(product.getProductPrice()
                            .multiply(new BigDecimal(request.getQuantity())))
                    .selectedAddons(request.getAddons() != null ?
                            request.getAddons() : new HashMap<>())
                    .build();
            cartItemRepository.save(newItem);
        }

        product.setAmountInStock(product.getAmountInStock() - request.getQuantity());
        product.setAmountSold(product.getAmountSold() + request.getQuantity());
        productRepository.save(product);

        return cartItemRepository.findByCartId(cart.getCartId());
    }

    @Override
    @Transactional
    public void removeItemFromCart(AddOrRemoveFromCartRequest request, UUID userID) {
        Users user = userRepository.findById(userID)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));

        Cart cart = cartRepository.findByUserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Cart not found for user"));

        Product product = productRepository.findById(request.getProductID())
                .orElseThrow(() -> new ProductNotFound("Product Not Found"));

        Optional<CartItem> existingItem = cartItemRepository
                .findByCartIdAndProductId(cart.getCartId(), product.getProductId());

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            if (item.getQuantity() > request.getQuantity()) {
                item.setQuantity(item.getQuantity() - request.getQuantity());
                item.setPrice(product.getProductPrice()
                        .multiply(new BigDecimal(item.getQuantity())));
                cartItemRepository.save(item);
            } else {
                cartItemRepository.delete(item);
            }
        }
    }

    @Override
    @Transactional
    public void clearCart(UUID userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));

        Optional<Cart> cartOptional = cartRepository.findByUserId(user.getUserId());
        if (cartOptional.isPresent()) {
            UUID cartId = cartOptional.get().getCartId();
            cartItemRepository.deleteByCartId(cartId);
        }else{
            log.error("failed to clear cart for user {}", user);
        }
    }

    @Override
    @Cacheable(value = "cartItems")
    public List<CartItem> fetchCartItems(UUID userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));

        Cart cart = cartRepository.findByUserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("UserCart Not Found"));

        List<CartItem> items = cartItemRepository.findByCartId(cart.getCartId());
        if (items.isEmpty()) {
            return List.of();
        }
        return items;
    }

    public List<CartItemProjection> fetchUserCartItems(UUID userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User Not Found"));

        Optional<Cart> cartOptional = cartRepository.findByUserId(user.getUserId());
        if (cartOptional.isEmpty()) {
            return List.of();
        }

        List<CartItemProjection> userCart = cartItemRepository
                .findCartItemsByCartId(cartOptional.get().getCartId());

        return userCart.isEmpty() ? List.of() : userCart;
    }
}
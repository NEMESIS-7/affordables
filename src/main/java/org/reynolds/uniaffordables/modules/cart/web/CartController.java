package org.reynolds.uniaffordables.modules.cart.web;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.reynolds.uniaffordables.modules.cart.dto.AddOrRemoveFromCartRequest;
import org.reynolds.uniaffordables.modules.cart.service.CartService;
import org.reynolds.uniaffordables.modules.config.JWTService;
import org.reynolds.uniaffordables.modules.product.exceptions.ProductNotFound;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("api/v1/cart")
public class CartController {
    private final CartService cartService;
    private final HttpServletRequest request;
    private final JWTService jwtService;

    public CartController(CartService cartService,
                          HttpServletRequest request,
                          JWTService jwtService) {
        this.cartService = cartService;
        this.request = request;
        this.jwtService = jwtService;
    }

    private UUID extractID(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = authHeader.substring(7);
        return jwtService.extractUserId(token);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody AddOrRemoveFromCartRequest addRequest) {
        try {
            UUID userID = extractID(request);
            return new ResponseEntity<>(cartService.addItemToCart(addRequest, userID), HttpStatus.OK);

        } catch (UserNotFoundException | ProductNotFound e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/remove-item")
    public ResponseEntity<?> removeFromCart(@RequestBody AddOrRemoveFromCartRequest removeRequest) {
        UUID userID = jwtService.getUserId(request);
        try {
            cartService.removeItemFromCart(removeRequest, userID);
            return new ResponseEntity<>("Item deleted successfully", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart() {
        try {
            UUID userId = jwtService.getUserId(request);
            cartService.clearCart(userId);
        } catch (UserNotFoundException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>("Cart cleared successfully", HttpStatus.OK);
    }

    @GetMapping("/get-items")
    public ResponseEntity<?> getCartItems() {
        UUID userID = jwtService.getUserId(request);
        try {
            return ResponseEntity.ok(cartService.fetchUserCartItems(userID));
        } catch (Exception e) {
            log.error("failed to fetch cart items for user {}", userID, e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
}
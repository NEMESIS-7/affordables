package org.reynolds.uniaffordables.modules.order.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.reynolds.uniaffordables.modules.cart.exception.EmptyCart;
import org.reynolds.uniaffordables.modules.config.JWTService;
import org.reynolds.uniaffordables.modules.order.dto.BuyNow;
import org.reynolds.uniaffordables.modules.order.dto.OrderItemResponse;
import org.reynolds.uniaffordables.modules.order.enums.OrderStatus;
import org.reynolds.uniaffordables.modules.order.service.OrderService;
import org.reynolds.uniaffordables.modules.payment.dto.PaymentResponse;
import org.reynolds.uniaffordables.modules.product.exceptions.ProductNotFound;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("api/v1/order")
public class OrderController {
    private final OrderService orderService;
    private final HttpServletRequest request;
    private final JWTService jwtService;

    public OrderController(OrderService orderService,
                           HttpServletRequest request,
                           JWTService jwtService) {
        this.orderService = orderService;
        this.request = request;
        this.jwtService = jwtService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout() {
        UUID userId = jwtService.getUserId(request);

        PaymentResponse response;
        try {
            response = orderService.checkout(userId);
        } catch (UserNotFoundException | EmptyCart e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/customer/get-order")
    public ResponseEntity<?> getCustomerOrder() {
        UUID userID = null;
        try {
            userID = jwtService.getUserId(request);
            List<OrderItemResponse> orders = orderService.getBuyerOrderV2(userID);

            return new ResponseEntity<>(orders, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error retrieving orders for user {}", userID, e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/buy-now")
    public ResponseEntity<?> buyNow(@RequestBody BuyNow buyNow) {
        try{
            UUID userId = jwtService.getUserId(request);
            buyNow.setUserID(userId);
            return new ResponseEntity<>(orderService.buyNow(buyNow), HttpStatus.OK);
        }catch (UserNotFoundException | ProductNotFound e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/get-order/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable UUID orderId) {
        try{
            return new ResponseEntity<>(orderService.getOrderById(orderId), HttpStatus.OK);
        }catch (RuntimeException e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/callback")
    public String callback() {
        return "Hello World";
    }

    @PutMapping("/update-status")
    public ResponseEntity<?> updateStatus(@RequestParam UUID orderId, @RequestParam OrderStatus status) {
        try{
            return new ResponseEntity<>(orderService.updateOrderStatus(orderId, status), HttpStatus.OK);
        }catch (RuntimeException e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<?> getSellerOrders(@PathVariable UUID sellerId) {
        try{
            UUID sellerID = jwtService.getSellerId(request);
            System.out.println("sellerId: " + sellerID);
            return new ResponseEntity<>(orderService.getSellerOrder(sellerID), HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/seller/pending/{sellerId}")
    public ResponseEntity<?> getSellerPendingOrders(@PathVariable UUID sellerId) {
        try{
            return new ResponseEntity<>(orderService.getSellerPendingOrders(sellerId), HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/buyer/pending/{buyerID}")
    public ResponseEntity<?> getBuyerPendingOrders(@PathVariable UUID buyerID) {
        try{
            return new ResponseEntity<>(orderService.getBuyerPendingOrders(buyerID), HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

}

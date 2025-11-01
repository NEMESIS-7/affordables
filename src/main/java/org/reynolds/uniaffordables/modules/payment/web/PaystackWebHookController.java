package org.reynolds.uniaffordables.modules.payment.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.reynolds.uniaffordables.modules.auth.dto.EmailRequest;
import org.reynolds.uniaffordables.modules.cart.repo.CartRepository;
import org.reynolds.uniaffordables.modules.config.EmailService;
import org.reynolds.uniaffordables.modules.order.models.CustomerOrders;
import org.reynolds.uniaffordables.modules.order.repo.OrderRepository;
import org.reynolds.uniaffordables.modules.user.enums.Roles;
import org.reynolds.uniaffordables.modules.user.enums.SellerStatus;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.SellersRepository;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.thymeleaf.context.Context;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.reynolds.uniaffordables.modules.order.enums.OrderStatus.PAID;

@Slf4j
@RestController
@RequestMapping("api/v1/paystack")
public class PaystackWebHookController {
    private final OrderRepository orderRepository;
    private static final String API_SECRET_KEY = System.getenv("PAYSTACK_SECRET");
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final SellersRepository sellersRepository;
    private final EmailService emailService;

    public PaystackWebHookController(OrderRepository orderRepository,
                                     CartRepository cartRepository,
                                     UserRepository userRepository,
                                     SellersRepository sellersRepository,
                                     EmailService emailService) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.sellersRepository = sellersRepository;
        this.emailService = emailService;
    }

    @PostMapping("/webhook")
    @Transactional
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("x-paystack-signature") String signature) {
        try {
            // Verify the signature
            if (!isValidSignature(payload, signature)) {
                log.warn("Invalid webhook signature received");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode payloadJson = mapper.readTree(payload);
            String reference = payloadJson.path("data").path("reference").asText();
            String transactionId = payloadJson.path("data").path("id").asText();

            log.info("Processing webhook for reference: {}", reference);

            // Check if this is a seller registration payment
            Optional<Sellers> sellerOpt = sellersRepository.findById(UUID.fromString(reference));
            if (sellerOpt.isPresent()) {
                return handleSellerPayment(sellerOpt.get());
            }

            // Check if this is an order payment
            List<CustomerOrders> orders = orderRepository.findByReference(reference);
            if (!orders.isEmpty()) {
                return handleOrderPayment(orders, reference);
            }

            log.warn("No matching seller or order found for reference: {}", reference);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Reference not found");

        } catch (Exception e) {
            log.error("Error processing webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred: " + e.getMessage());
        }
    }

    /**
     * Handle seller registration payment webhook
     */
    private ResponseEntity<String> handleSellerPayment(Sellers seller) {
        try {
            log.info("Processing seller payment for seller ID: {}", seller.getSellerId());

            // Get the user associated with this seller
            Users user = userRepository.findById(seller.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found for seller: " + seller.getSellerId()));

            // Update user role to SELLER
            user.setRole(Roles.SELLER);
            userRepository.save(user);

            // Activate seller account
            seller.setStatus(SellerStatus.ACTIVE);
            sellersRepository.save(seller);

            // Notify admins about new seller payment
            notifyAdminsAboutSellerPayment(seller);

            log.info("Seller payment processed successfully for seller ID: {}", seller.getSellerId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Seller payment processed: " + seller.getSellerId());

        } catch (Exception e) {
            log.error("Error processing seller payment for seller ID: {}", seller.getSellerId(), e);
            throw new RuntimeException("Failed to process seller payment", e);
        }
    }

    /**
     * Handle order payment webhook
     */
    private ResponseEntity<String> handleOrderPayment(List<CustomerOrders> orders, String reference) {
        try {
            log.info("Processing order payment for {} orders with reference: {}", orders.size(), reference);

            // Update all orders with this reference to PAID status
            for (CustomerOrders order : orders) {
                order.setStatus(PAID);
                orderRepository.save(order);
                log.info("Order {} marked as PAID", order.getOrderID());
            }

            // Clear the buyer's cart after successful payment
            CustomerOrders firstOrder = orders.get(0);
            UUID userId = firstOrder.getUserId();

            // Get user's cart
            cartRepository.findByUserId(userId).ifPresent(cart -> {
                // Clear all cart items
                cartRepository.clearCartItems(cart.getCartId());
                log.info("Cart cleared for user: {}", userId);
            });

            log.info("Order payment processed successfully for reference: {}", reference);
            return ResponseEntity.ok("Order payment processed successfully");

        } catch (Exception e) {
            log.error("Error processing order payment for reference: {}", reference, e);
            throw new RuntimeException("Failed to process order payment", e);
        }
    }

    /**
     * Notify all admins about a new seller payment
     */
    private void notifyAdminsAboutSellerPayment(Sellers seller) {
        try {
            List<Users> admins = userRepository.findByRole(Roles.ADMIN);

            if (admins.isEmpty()) {
                log.warn("No admins found to notify about seller payment");
                return;
            }

            for (Users admin : admins) {
                try {
                    EmailRequest adminAlert = new EmailRequest();
                    adminAlert.setRecipient(admin.getEmail());
                    adminAlert.setSubject("New Seller Payment Confirmation");

                    Context adminContext = new Context();
                    adminContext.setVariable("sellerID", seller.getSellerId());
                    adminContext.setVariable("businessName", seller.getBusinessName());
                    adminContext.setVariable("ownerName", seller.getOwnerName());

                    emailService.sendEmail(adminAlert, "SellerPaymentConfirmationToAdmin", adminContext);

                    log.info("Admin notification sent to: {}", admin.getEmail());
                } catch (Exception e) {
                    log.error("Failed to send email to admin: {}", admin.getEmail(), e);
                    // Continue with other admins even if one fails
                }
            }
        } catch (Exception e) {
            log.error("Error notifying admins about seller payment", e);
            // Don't throw - this shouldn't fail the webhook processing
        }
    }

    /**
     * Validate the Paystack webhook signature using HMAC-SHA512
     */
    private boolean isValidSignature(String payload, String signature) {
        try {
            // Create HMAC-SHA512 signature
            Mac sha512Hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKey = new SecretKeySpec(API_SECRET_KEY.getBytes(), "HmacSHA512");
            sha512Hmac.init(secretKey);
            byte[] hashedPayload = sha512Hmac.doFinal(payload.getBytes());

            // Convert the hashed payload to a hex string
            String expectedSignature = Hex.encodeHexString(hashedPayload);

            // Compare the signature (case-sensitive)
            boolean isValid = expectedSignature.equals(signature);

            if (!isValid) {
                log.warn("Signature mismatch. Expected: {}, Received: {}",
                        expectedSignature.substring(0, 10) + "...",
                        signature.substring(0, 10) + "...");
            }

            return isValid;

        } catch (Exception e) {
            log.error("Failed to validate webhook signature", e);
            return false;
        }
    }
}
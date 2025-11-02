package org.reynolds.uniaffordables.modules.payment.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.cdimascio.dotenv.Dotenv;
import org.reynolds.uniaffordables.modules.cart.repo.CartItemRepository;
import org.reynolds.uniaffordables.modules.cart.repo.CartRepository;
import org.reynolds.uniaffordables.modules.order.enums.OrderStatus;
import org.reynolds.uniaffordables.modules.order.models.CustomerOrders;
import org.reynolds.uniaffordables.modules.order.repo.OrderRepository;
import org.reynolds.uniaffordables.modules.payment.dto.PaymentRequest;
import org.reynolds.uniaffordables.modules.payment.dto.PaymentResponse;
import org.reynolds.uniaffordables.modules.payment.repository.PaymentRepository;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class PaymentService {
    private final RestTemplate restTemplate;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;

    Dotenv dotenv = Dotenv.configure().load();
    private final String secretKey = dotenv.get("PAYSTACK_SECRET") ;

    public PaymentService(RestTemplate restTemplate,
                          PaymentRepository paymentRepository,
                          UserRepository userRepository,
                          OrderRepository orderRepository,
                          CartItemRepository cartItemRepository,
                          CartRepository cartRepository) {
        this.restTemplate = restTemplate;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
    }

    //    @Override
    public PaymentResponse processPayment(String userEmail, BigDecimal totalAmount, Map<String, BigDecimal> vendorShares) throws JsonProcessingException {
        List<Map<String, Object>> subAccounts = new ArrayList<>();
        BigDecimal total = totalAmount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP);
        System.out.println("total amount: " + total);

        // Add vendor splits (70% of their product sale)
        for (Map.Entry<String, BigDecimal> entry : vendorShares.entrySet()) {
            BigDecimal vendor = entry.getValue()
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.HALF_UP);
            System.out.println("vendor share:  " + vendor);

            Map<String, Object> subAccount = new HashMap<>();
            subAccount.put("subaccount", entry.getKey());
            subAccount.put("share", vendor.toString());
            subAccounts.add(subAccount);
            System.out.println("subAccounts: " + subAccount);
        }

        // Configure split
        Map<String, Object> split = new HashMap<>();
        split.put("type", "flat");
        split.put("subaccounts", subAccounts);
        System.out.println("split: " + split);

        // Create payment request
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setEmail(userEmail);
        paymentRequest.setAmount(total.toString()); // Convert to String
        paymentRequest.setReference(UUID.randomUUID()); // Convert to String
        paymentRequest.setSplit(split);


        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + secretKey);
        headers.set("Content-Type", "application/json");

        // To debug the actual JSON being sent
        ObjectMapper mapper = new ObjectMapper();
        String jsonRequest = mapper.writeValueAsString(paymentRequest);
        System.out.println("JSON being sent to Paystack: " + jsonRequest);

        HttpEntity<PaymentRequest> request = new HttpEntity<>(paymentRequest, headers);

        String  url = "https://api.paystack.co/transaction/initialize";

        Users users = userRepository.findByEmailOrPhone(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        UUID userId = users.getUserId();


        List<CustomerOrders> customerOrders = orderRepository.findByUserIdAndStatus(userId, OrderStatus.PENDING);
        if (customerOrders.isEmpty()) {
            throw new RuntimeException("Orders not found");
        }

        ResponseEntity<PaymentResponse> response = restTemplate.exchange(url, HttpMethod.POST, request, PaymentResponse.class);

        String reference = request.getBody().getReference().toString();
        for(CustomerOrders customerOrdersItem : customerOrders) {
            customerOrdersItem.setReference(reference);
            response.getBody().getData().setAmount(totalAmount);
        }
        orderRepository.saveAll(customerOrders);


        return response.getBody();
    }

    public void refundPayment(UUID paymentId) {
    }
}
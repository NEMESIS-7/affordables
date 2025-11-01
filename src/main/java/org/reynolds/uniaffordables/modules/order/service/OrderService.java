package org.reynolds.uniaffordables.modules.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.reynolds.uniaffordables.modules.cart.exception.EmptyCart;
import org.reynolds.uniaffordables.modules.cart.models.Cart;
import org.reynolds.uniaffordables.modules.cart.models.CartItem;
import org.reynolds.uniaffordables.modules.cart.repo.CartItemRepository;
import org.reynolds.uniaffordables.modules.cart.repo.CartRepository;
import org.reynolds.uniaffordables.modules.config.EmailService;
import org.reynolds.uniaffordables.modules.order.dto.*;
import org.reynolds.uniaffordables.modules.order.enums.OrderStatus;
import org.reynolds.uniaffordables.modules.order.models.CustomerOrders;
import org.reynolds.uniaffordables.modules.order.models.OrderItem;
import org.reynolds.uniaffordables.modules.order.models.Payment;
import org.reynolds.uniaffordables.modules.order.repo.OrderItemRepository;
import org.reynolds.uniaffordables.modules.order.repo.OrderRepository;
import org.reynolds.uniaffordables.modules.order.util.Mapper;
import org.reynolds.uniaffordables.modules.payment.dto.PaymentResponse;
import org.reynolds.uniaffordables.modules.payment.repository.PaymentRepository;
import org.reynolds.uniaffordables.modules.payment.repository.SubAccountRepository;
import org.reynolds.uniaffordables.modules.payment.service.PaymentService;
import org.reynolds.uniaffordables.modules.product.exceptions.ProductNotFound;
import org.reynolds.uniaffordables.modules.product.models.Product;
import org.reynolds.uniaffordables.modules.product.repo.ProductRepository;
import org.reynolds.uniaffordables.modules.user.exceptions.UserNotFoundException;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.SellersRepository;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.reynolds.uniaffordables.modules.order.enums.OrderStatus.PENDING;
import static org.reynolds.uniaffordables.modules.order.enums.PaymentMethod.MOMO;

@Service
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final EmailService emailService;
    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final SellersRepository sellersRepository;
    private final SubAccountRepository subAccountRepository;
    private final CartItemRepository cartItemRepository;

    public OrderService(UserRepository userRepository,
                        OrderRepository orderRepository,
                        CartRepository cartRepository,
                        EmailService emailService,
                        PaymentService paymentService,
                        PaymentRepository paymentRepository,
                        OrderItemRepository orderItemRepository,
                        ProductRepository productRepository,
                        SellersRepository sellersRepository,
                        SubAccountRepository subAccountRepository, CartItemRepository cartItemRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.emailService = emailService;
        this.paymentService = paymentService;
        this.paymentRepository = paymentRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.sellersRepository = sellersRepository;
        this.subAccountRepository = subAccountRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public PaymentResponse checkout(UUID userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // Get cart for user
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EmptyCart("Cart not found"));

        // Get cart items for the cart
        List<CartItem> cartItems = cartRepository.findCartItemsByCartId(cart.getCartId());

        if (cartItems.isEmpty()) {
            throw new EmptyCart("Cart is empty");
        }

        // Create order
        CustomerOrders customerOrders = new CustomerOrders();
        customerOrders.setUserId(userId);
        customerOrders.setCreatedAt(LocalDateTime.now().withSecond(0).withNano(0));
        customerOrders.setStatus(PENDING);

        // Save order first to get the order ID
        customerOrders = orderRepository.save(customerOrders);

        // Get all products for cart items
        List<UUID> productIds = cartItems.stream()
                .map(CartItem::getProductId)
                .collect(Collectors.toList());
        Map<UUID, Product> productMap = productRepository.findAllByProductIdIn(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        // Create order items
        List<OrderItem> checkoutItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = productMap.get(cartItem.getProductId());
            if (product == null) {
                throw new ProductNotFound("Product not found: " + cartItem.getProductId());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setCustomerOrders(customerOrders);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());

            // Get addons from cart item
            Map<String, BigDecimal> selectedAddons = cartItemRepository.getSelectedAddons(cartItem.getCartItemId());
            orderItem.setAddons(selectedAddons);

            BigDecimal addonsPrice = selectedAddons.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            BigDecimal unitPrice = cartItem.getPrice().add(addonsPrice.divide(BigDecimal.valueOf(cartItem.getQuantity())));
            BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            orderItem.setPrice(unitPrice);
            orderItem.setTotal(totalPrice);
            checkoutItems.add(orderItem);
        }

        // Save all order items
        orderItemRepository.saveAll(checkoutItems);

        // Calculate total
        BigDecimal totalPrice = checkoutItems.stream()
                .map(OrderItem::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        customerOrders.setTotalPrice(totalPrice);

        // Calculate vendor shares
        Map<String, BigDecimal> vendorShares = new HashMap<>();
        for (CartItem cartItem : cartItems) {
            Product product = productMap.get(cartItem.getProductId());

            Map<String, BigDecimal> selectedAddons = cartItemRepository.getSelectedAddons(cartItem.getCartItemId());
            BigDecimal addonsPerItem = selectedAddons.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal unitPriceWithAddons = product.getProductPrice().add(addonsPerItem);
            BigDecimal itemTotal = unitPriceWithAddons.multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            // Get seller's subaccount code
            String vendorSubaccountCode = subAccountRepository.findSubAccountCodeBySellerId(product.getSeller().getSellerId())
                    .orElseThrow(() -> new RuntimeException("SubAccount not found for seller"));

            BigDecimal sellerShare = itemTotal.multiply(BigDecimal.valueOf(0.7));
            vendorShares.merge(vendorSubaccountCode, sellerShare, BigDecimal::add);
        }

        orderRepository.save(customerOrders);

        // Update product sales
        for (CartItem cartItem : cartItems) {
            productRepository.incrementAmountSold(cartItem.getProductId(), cartItem.getQuantity());
        }

        try {
            // Process payment through Paystack
            PaymentResponse paymentResponse = paymentService.processPayment(
                    user.getEmail(),
                    customerOrders.getTotalPrice(),
                    vendorShares
            );

            // Create payment record
            Payment payment = new Payment();
            payment.setPaymentDate(LocalDateTime.now());
            payment.setPaymentMethod(MOMO);
            payment.setAmount(customerOrders.getTotalPrice().doubleValue());
            payment.setOrderId(customerOrders.getOrderID());
            paymentRepository.save(payment);

            // Update order with payment reference
            customerOrders.setPaymentId(payment.getPaymentId());
            customerOrders.setReference(paymentResponse.getData().getReference());
            orderRepository.save(customerOrders);

            // Clear cart after successful checkout
            cartRepository.clearCartItems(cart.getCartId());

            return paymentResponse;

        } catch (Exception e) {
            // Handle payment failure - order remains PENDING
            customerOrders.setStatus(PENDING);
            orderRepository.save(customerOrders);
            throw new RuntimeException("Payment processing failed: " + e.getMessage(), e);
        }
    }

    @Transactional
    public PaymentResponse buyNow(BuyNow request) throws JsonProcessingException {
        Users user = userRepository.findById(request.getUserID())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Product product = productRepository.findById(request.getProductID())
                .orElseThrow(() -> new ProductNotFound("Product not found"));

        BigDecimal productPrice = product.getProductPrice();

        BigDecimal addonsPrice = request.getAddons().values()
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal unitPrice = productPrice.add(addonsPrice);
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

        // Get seller's subaccount code
        String sellerSubAccountCode = subAccountRepository.findSubAccountCodeBySellerId(product.getSeller().getSellerId())
                .orElseThrow(() -> new RuntimeException("SubAccount not found for seller"));

        Map<String, BigDecimal> vendorShare = new HashMap<>();
        BigDecimal sellerShare = totalPrice.multiply(BigDecimal.valueOf(0.7));
        vendorShare.put(sellerSubAccountCode, sellerShare);

        // Create order
        CustomerOrders customerOrders = new CustomerOrders();
        customerOrders.setUserId(request.getUserID());
        customerOrders.setCreatedAt(LocalDateTime.now().withSecond(0).withNano(0));
        customerOrders.setStatus(PENDING);
        customerOrders.setTotalPrice(totalPrice);

        customerOrders = orderRepository.save(customerOrders);

        // Create order item
        OrderItem orderItem = new OrderItem();
        orderItem.setCustomerOrders(customerOrders);
        orderItem.setProduct(product);
        orderItem.setQuantity(request.getQuantity());
        orderItem.setPrice(unitPrice);
        orderItem.setTotal(totalPrice);
        orderItem.setAddons(request.getAddons());

        orderItemRepository.save(orderItem);

        // Update product inventory
        productRepository.incrementAmountSold(product.getProductId(), request.getQuantity());
        productRepository.decrementStock(product.getProductId(), request.getQuantity());

        try {
            PaymentResponse paymentResponse = paymentService.processPayment(
                    user.getEmail(),
                    totalPrice,
                    vendorShare
            );

            // Create payment record
            Payment payment = new Payment();
            payment.setPaymentDate(LocalDateTime.now());
            payment.setPaymentMethod(MOMO);
            payment.setAmount(totalPrice.doubleValue());
            payment.setOrderId(customerOrders.getOrderID());
            paymentRepository.save(payment);

            // Update order
            customerOrders.setPaymentId(payment.getPaymentId());
            customerOrders.setReference(paymentResponse.getData().getReference());
            orderRepository.save(customerOrders);

            return paymentResponse;

        } catch (Exception e) {
            customerOrders.setStatus(PENDING);
            orderRepository.save(customerOrders);
            throw new RuntimeException("Payment processing failed: " + e.getMessage(), e);
        }
    }

    public Optional<CustomerOrders> getOrderById(UUID id) {
        return orderRepository.findById(id);
    }

    @Cacheable(value = "orders")
    public List<CustomerOrders> getBuyerOrders(UUID buyerID) {
        return orderRepository.findByUserId(buyerID);
    }

    public CustomerOrders updateOrderStatus(UUID orderId, OrderStatus status) {
        CustomerOrders customerOrders = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        customerOrders.setStatus(status);
        return orderRepository.save(customerOrders);
    }

    public List<OrderItemProjection> getBuyerOrder(UUID userId) {
        List<OrderItemProjection> buyerOrders = orderItemRepository.findByUserId(userId);
        if (buyerOrders.isEmpty()) {
            return List.of();
        }
        return buyerOrders;
    }

    public List<SellerOrderDTO> getSellerOrder(UUID sellerID) {
        List<SellerOrderDTO> sellerOrder = orderItemRepository.findSellerOrders(sellerID);
        if (sellerOrder.isEmpty()) {
            return List.of();
        }
        return enrichSellerOrders(sellerOrder);
    }

    private List<SellerOrderDTO> enrichSellerOrders(List<SellerOrderDTO> sellerOrder) {
        // Collect all unique user IDs and product IDs
        Set<UUID> userIds = sellerOrder.stream()
                .map(SellerOrderDTO::getUserId)
                .collect(Collectors.toSet());

        Set<UUID> productIds = sellerOrder.stream()
                .map(SellerOrderDTO::getProductId)
                .collect(Collectors.toSet());

        // Batch fetch users and products
        Map<UUID, Users> userMap = userRepository.findAllByUserIdIn(new ArrayList<>(userIds))
                .stream()
                .collect(Collectors.toMap(Users::getUserId, u -> u));

        Map<UUID, Product> productMap = productRepository.findAllByProductIdIn(new ArrayList<>(productIds))
                .stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        // Enrich DTOs
        for (SellerOrderDTO order : sellerOrder) {
            Users user = userMap.get(order.getUserId());
            if (user == null) {
                throw new UserNotFoundException("User not found: " + order.getUserId());
            }
            order.setUser(user);

            Product product = productMap.get(order.getProductId());
            if (product == null) {
                throw new ProductNotFound("Product not found: " + order.getProductId());
            }
            order.setImages(product.getMedia());
        }
        return sellerOrder;
    }

    public List<SellerOrderDTO> getSellerPendingOrders(UUID sellerID) {
        List<SellerOrderDTO> sellerOrders = orderItemRepository.findSellerPendingOrders(sellerID);
        return enrichSellerOrders(sellerOrders);
    }

    public List<BuyerOrderDTO> getBuyerPendingOrders(UUID buyerID) {
        List<BuyerOrderDTO> buyerOrders = orderItemRepository.findBuyerPendingOrders(buyerID);

        // Batch fetch sellers
        Set<UUID> sellerIds = buyerOrders.stream()
                .map(BuyerOrderDTO::getSellerID)
                .collect(Collectors.toSet());

        Map<UUID, Sellers> sellerMap = sellersRepository.findAllBySellerIdIn(new ArrayList<>(sellerIds))
                .stream()
                .collect(Collectors.toMap(Sellers::getSellerId, s -> s));

        // Enrich DTOs
        for (BuyerOrderDTO order : buyerOrders) {
            Sellers seller = sellerMap.get(order.getSellerID());
            if (seller == null) {
                throw new UserNotFoundException("Seller not found: " + order.getSellerID());
            }
            order.setSeller(seller);
        }
        return buyerOrders;
    }

    @Transactional(readOnly = true)
    public List<OrderItemResponse> getBuyerOrderV2(UUID userId) {
        List<OrderItemProjection> lite = orderItemRepository.findLiteByUserId(userId);
        if (lite.isEmpty()) return List.of();

        // Collect IDs for batch fetching
        List<UUID> productIds = lite.stream()
                .map(OrderItemProjection::getProductId)
                .distinct()
                .toList();

        List<UUID> sellerIds = lite.stream()
                .map(OrderItemProjection::getSellerId)
                .distinct()
                .toList();

        List<UUID> orderIds = lite.stream()
                .map(OrderItemProjection::getOrderId)
                .distinct()
                .toList();

        // Batch fetch entities
        Map<UUID, Product> productMap = productRepository.findAllByProductIdIn(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        Map<UUID, Sellers> sellerMap = sellersRepository.findAllBySellerIdIn(sellerIds)
                .stream()
                .collect(Collectors.toMap(Sellers::getSellerId, s -> s));

        Map<UUID, CustomerOrders> orderMap = orderRepository.findAllByOrderIDIn(orderIds)
                .stream()
                .collect(Collectors.toMap(CustomerOrders::getOrderID, o -> o));

        // Build responses
        List<OrderItemResponse> responses = new ArrayList<>();
        for (OrderItemProjection item : lite) {
            OrderItemResponse r = new OrderItemResponse();
            r.setOrderItemId(item.getOrderItemId());
            r.setQuantity(item.getQuantity());
            r.setPrice(item.getPrice());
            r.setTotal(item.getTotal());

            // Get addons for this order item
            Map<String, BigDecimal> addons = orderItemRepository.findAddonsByOrderItemId(item.getOrderItemId());
            r.setAddons(addons != null ? addons : Collections.emptyMap());

            // Map product
            Product p = productMap.get(item.getProductId());
            if (p != null) {
                ProductResponse pr = Mapper.toProductResponse(p);

                // Map seller
                Sellers s = sellerMap.get(item.getSellerId());
                if (s != null) {
                    pr.setSeller(Mapper.toSellerResponse(s));
                }
                r.setProduct(pr);
            }

            // Map order
            CustomerOrders co = orderMap.get(item.getOrderId());
            if (co != null) {
                OrderResponse or = Mapper.toOrderResponse(co);
                r.setOrder(or);
            }

            responses.add(r);
        }
        return responses;
    }
}
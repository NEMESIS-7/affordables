package org.reynolds.uniaffordables.modules.order.util;

import org.reynolds.uniaffordables.modules.order.dto.OrderResponse;
import org.reynolds.uniaffordables.modules.order.dto.ProductResponse;
import org.reynolds.uniaffordables.modules.order.dto.SellerResponse;
import org.reynolds.uniaffordables.modules.order.dto.UserResponse;
import org.reynolds.uniaffordables.modules.order.models.CustomerOrders;
import org.reynolds.uniaffordables.modules.product.models.Product;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.springframework.stereotype.Component;

/**
 * Utility class for mapping entity models to DTOs.
 * This mapper works with unidirectional relationships and does NOT navigate
 * bidirectional references. Parent entities must be fetched separately and
 * passed to the mapper methods when needed.
 */
@Component
public class Mapper {

    /**
     * Convert Product entity to ProductResponse DTO
     * @param p Product entity
     * @return ProductResponse DTO
     */
    public static ProductResponse toProductResponse(Product p) {
        if (p == null) return null;

        ProductResponse r = new ProductResponse();
        r.setProductId(p.getProductId());
        r.setProductName(p.getProductName());
        r.setProductPrice(p.getProductPrice());
        r.setCategory(p.getCategory());
        r.setSubcategory(p.getSubcategory());
        r.setAmountInStock(p.getAmountInStock());
        r.setAdOnsPrices(p.getAdOnsPrices());
        r.setMedia(p.getMedia());

        // Product has unidirectional reference to Seller, so we can map it directly
        if (p.getSeller() != null) {
            r.setSeller(toSellerResponse(p.getSeller()));
        }

        r.setProductDescription(p.getProductDescription());
        r.setPromoCodes(p.getPromoCodes());
        r.setAmountSold(p.getAmountSold());
        r.setPaymentMethod(p.getPaymentMethod());
        r.setDeliveryType(p.getDeliveryType());
        r.setProductCreationDate(p.getProductCreationDate());
        r.setProductUpdateDate(p.getProductUpdateDate());

        return r;
    }

    /**
     * Convert Sellers entity to SellerResponse DTO
     * @param s Sellers entity
     * @return SellerResponse DTO
     */
    public static SellerResponse toSellerResponse(Sellers s) {
        if (s == null) return null;

        SellerResponse r = new SellerResponse();
        r.setSellerId(s.getSellerId());
        r.setBusinessName(s.getBusinessName());
        r.setOwnerName(s.getOwnerName());
        r.setUserReferences(s.getUserReferences());
        r.setSellerIdCard(s.getSellerIdCard());
        r.setStatus(s.getStatus());
        r.setAddress(s.getAddress());
        r.setCity(s.getCity());
        r.setRegion(s.getRegion());

        // Note: Seller no longer has bidirectional reference to User
        // If you need user info, fetch it separately using s.getUserId()

        return r;
    }

    /**
     * Convert CustomerOrders entity to OrderResponse DTO
     * @param o CustomerOrders entity
     * @return OrderResponse DTO
     *
     * Note: This method does NOT include user information since CustomerOrders
     * only stores userId. If you need user details, fetch the User entity
     * separately and use the overloaded method.
     */
    public static OrderResponse toOrderResponse(CustomerOrders o) {
        if (o == null) return null;

        OrderResponse r = new OrderResponse();
        r.setOrderID(o.getOrderID());
        r.setTotalPrice(o.getTotalPrice());
        r.setStatus(o.getStatus());
        r.setReference(o.getReference());

        // CustomerOrders no longer has bidirectional reference to User
        // User info must be fetched separately if needed

        return r;
    }

    /**
     * Convert CustomerOrders entity to OrderResponse DTO with User information
     * @param o CustomerOrders entity
     * @param user Users entity (fetched separately)
     * @return OrderResponse DTO with user info
     */
    public static OrderResponse toOrderResponse(CustomerOrders o, Users user) {
        if (o == null) return null;

        OrderResponse r = toOrderResponse(o);
        if (user != null) {
            r.setUser(toUserResponse(user));
        }

        return r;
    }

    /**
     * Convert Users entity to UserResponse DTO
     * @param u Users entity
     * @return UserResponse DTO
     *
     * Note: This method does NOT include seller information since Users
     * no longer has bidirectional reference to Sellers. If you need seller
     * details, fetch the Sellers entity separately and use the overloaded method.
     */
    public static UserResponse toUserResponse(Users u) {
        if (u == null) return null;

        UserResponse r = new UserResponse();
        r.setUserId(u.getUserId());
        r.setEmail(u.getEmail());
        r.setFullName(u.getFullName());
        r.setPhone(u.getPhone());
        r.setRole(u.getRole());
        r.setCreatedAt(u.getCreatedAt());
        r.setEnabled(u.isEnabled());

        // Users no longer has bidirectional reference to Sellers
        // Seller info must be fetched separately if needed

        return r;
    }

    /**
     * Convert Users entity to UserResponse DTO with Seller information
     * @param u Users entity
     * @param seller Sellers entity (fetched separately)
     * @return UserResponse DTO with seller info
     */
    public static UserResponse toUserResponse(Users u, Sellers seller) {
        if (u == null) return null;

        UserResponse r = toUserResponse(u);
        if (seller != null) {
            r.setSellers(toSellerResponse(seller));
        }

        return r;
    }
}
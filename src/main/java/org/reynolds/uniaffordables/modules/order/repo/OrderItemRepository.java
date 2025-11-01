package org.reynolds.uniaffordables.modules.order.repo;

import org.reynolds.uniaffordables.modules.order.dto.BuyerOrderDTO;
import org.reynolds.uniaffordables.modules.order.dto.OrderItemProjection;
import org.reynolds.uniaffordables.modules.order.dto.SellerOrderDTO;
import org.reynolds.uniaffordables.modules.order.models.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
/*    @Query("""
            SELECT 
                new map(
                    co.createdAt as createdAt,
                    co.status as status,
                    co.totalPrice as totalPrice,
                    p.productName as productName,
                    oi.quantity as quantity,
                    oi.price as price,
                    oi.total as total,
                    s.businessName as sellerBusinessName,
                    s.ownerName as sellerOwnerName,
                    s.sellerId as sellerID,
                    null as seller,
                    co.orderID as orderId
                )
            FROM OrderItem oi
            JOIN oi.customerOrders co
            JOIN oi.product p
            JOIN p.seller s
            WHERE co.user.userId = :userID
            """)
    List<OrderItemProjection> findByUserId(UUID userID);

    @Query("""
            SELECT oi.orderItemId as orderItemId,
            p.productId as productId,
            p.productName as productName,
            oi.price as price,
            oi.quantity as quantity,
            oi.total as total,
            s.sellerId as sellerId,
            co.orderID as orderId,
            co.totalPrice as orderTotal,
            co.status as orderStatus
            FROM OrderItem oi
            JOIN oi.product p
            JOIN p.seller s
            JOIN oi.customerOrders co
            WHERE co.user.userId = :userID
            """)
    List<OrderItemProjection> findLiteByUserId(@Param("userID") UUID userID);

    @Query("""
              select new org.reynolds.uniaffordables.modules.order.dto.SellerOrderDTO(
                s.ownerName, s.businessName, co.id, co.createdAt, co.status, co.totalPrice,
                p.productName, oi.quantity, oi.price, (oi.quantity * oi.price), u.id, p.id
              )
              from OrderItem oi
                join oi.product p
                join p.seller s
                join oi.customerOrders co
                join co.user u
              where s.sellerId = :sellerId
            """)
    List<SellerOrderDTO> findSellerOrders(@Param("sellerId") UUID sellerId);

    @Query("SELECT new org.reynolds.uniaffordables.modules.order.dto.SellerOrderDTO( " +
            "s.ownerName, s.businessName, co.orderID, co.createdAt, " +
            "co.status, co.totalPrice, p.productName, oi.quantity, oi.price, oi.total, u.userId, p.productId) " +
            "FROM Sellers s " +
            "JOIN Product p ON s.sellerId = p.seller.sellerId " +
            "JOIN OrderItem oi ON p.productId = oi.product.productId " +
            "JOIN CustomerOrders co ON oi.customerOrders.orderID = co.orderID " +
            "JOIN Users u ON co.user.userId = u.userId " +
            "WHERE s.sellerId = :sellerId AND co.status = 'PENDING'")
    List<SellerOrderDTO> findSellerPendingOrders(@Param("sellerId") UUID sellerId);

    @Query("SELECT new org.reynolds.uniaffordables.modules.order.dto.BuyerOrderDTO( " +
            "co.orderID, co.createdAt, co.status, co.totalPrice, " +
            "p.productName, oi.quantity, oi.price, oi.total, s.businessName, s.ownerName, s.sellerId) " +
            "FROM CustomerOrders co " +
            "JOIN OrderItem oi ON co.orderID = oi.customerOrders.orderID " +
            "JOIN Product p ON oi.product.productId = p.productId " +
            "JOIN Sellers s ON p.seller.sellerId = s.sellerId " +
            "WHERE co.user.userId = :buyerId AND co.status = 'PENDING'")
    List<BuyerOrderDTO> findBuyerPendingOrders(@Param("buyerId") UUID buyerId);*/

    @Query("SELECT new org.reynolds.uniaffordables.modules.order.dto.BuyerOrderDTO( " +
            "co.orderID, co.createdAt, co.status, co.totalPrice, " +
            "p.productName, oi.quantity, oi.price, oi.total, s.businessName, s.ownerName, s.sellerId) " +
            "FROM CustomerOrders co " +
            "JOIN OrderItem oi ON co.orderID = oi.customerOrders.orderID " +
            "JOIN Product p ON oi.product.productId = p.productId " +
            "JOIN Sellers s ON p.seller.sellerId = s.sellerId " +
            "WHERE co.userId = :buyerId")
    List<BuyerOrderDTO> findBuyerOrders(@Param("buyerId") UUID buyerId);


    @Query("""
        SELECT oi FROM OrderItem oi 
        JOIN CustomerOrders o ON oi.customerOrders.orderID = o.orderID 
        WHERE o.userId = :userId
        ORDER BY o.createdAt DESC
    """)
    List<OrderItemProjection> findByUserId(@Param("userId") UUID userId);

    @Query("""
        SELECT oi FROM OrderItem oi 
        JOIN CustomerOrders o ON oi.customerOrders.orderID = o.orderID 
        JOIN Product p ON oi.product.productId = p.productId 
        WHERE p.seller.sellerId = :sellerId
        ORDER BY o.createdAt DESC
    """)
    List<SellerOrderDTO> findSellerOrders(@Param("sellerId") UUID sellerId);

    @Query("""
        SELECT oi FROM OrderItem oi 
        JOIN CustomerOrders o ON oi.customerOrders.orderID = o.orderID 
        JOIN Product p ON oi.product.productId = p.productId 
        WHERE p.seller.sellerId = :sellerId AND o.status = 'PENDING'
        ORDER BY o.createdAt DESC
    """)
    List<SellerOrderDTO> findSellerPendingOrders(@Param("sellerId") UUID sellerId);

    @Query("""
        SELECT oi FROM OrderItem oi 
        JOIN CustomerOrders o ON oi.customerOrders.orderID = o.orderID 
        WHERE o.userId = :buyerId AND o.status = 'PENDING'
        ORDER BY o.createdAt DESC
    """)
    List<BuyerOrderDTO> findBuyerPendingOrders(@Param("buyerId") UUID buyerId);

    @Query("""
        SELECT oi.orderItemId as orderItemId, 
               oi.quantity as quantity, 
               oi.price as price, 
               oi.total as total,
               oi.product.productId as productId,
               oi.product.seller.sellerId as sellerId,
               oi.customerOrders.orderID as orderId
        FROM OrderItem oi 
        JOIN CustomerOrders o ON oi.customerOrders.orderID = o.orderID 
        WHERE o.userId = :userId
        ORDER BY o.createdAt DESC
    """)
    List<OrderItemProjection> findLiteByUserId(@Param("userId") UUID userId);

    @Query("SELECT oi.addons FROM OrderItem oi WHERE oi.orderItemId = :orderItemId")
    Map<String, BigDecimal> findAddonsByOrderItemId(@Param("orderItemId") UUID orderItemId);



}

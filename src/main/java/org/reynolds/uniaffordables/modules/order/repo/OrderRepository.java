package org.reynolds.uniaffordables.modules.order.repo;

import org.reynolds.uniaffordables.modules.order.enums.OrderStatus;
import org.reynolds.uniaffordables.modules.order.models.CustomerOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<CustomerOrders, UUID> {
//    List<CustomerOrders> findByUser_UserIdAndStatus(UUID userUserId, OrderStatus status);

    List<CustomerOrders> findByUserIdAndStatus(UUID userId, OrderStatus status);

    List <CustomerOrders> findByReference(String reference);

//    List<CustomerOrders> findByUser_UserId(UUID userId);

    @Query("select c from CustomerOrders c where c.orderID = :orderID")
    Optional<CustomerOrders> findByOrderID(UUID orderID);

//    List<CustomerOrders> findAllByOrderIDIn(List<UUID> ids);

    @Query("SELECT o FROM CustomerOrders o WHERE o.userId = :userId ORDER BY o.createdAt DESC")
    List<CustomerOrders> findByUserId(@Param("userId") UUID userId);

    @Query("SELECT o FROM CustomerOrders o WHERE o.orderID IN :orderIds")
    List<CustomerOrders> findAllByOrderIDIn(@Param("orderIds") List<UUID> orderIds);
}

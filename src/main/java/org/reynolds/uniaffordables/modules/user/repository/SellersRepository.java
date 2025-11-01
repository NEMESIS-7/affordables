package org.reynolds.uniaffordables.modules.user.repository;

import org.reynolds.uniaffordables.modules.user.enums.SellerStatus;
import org.reynolds.uniaffordables.modules.user.models.Sellers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SellersRepository extends JpaRepository<Sellers, UUID> {
    @Query("SELECT s FROM Sellers s JOIN Users u WHERE u.email = :sellerEmail")
    Optional<Sellers> findBySellerEmail(@Param("sellerEmail") String sellerEmail);

    @Query("select s from Sellers s where s.userId = :userId")
    Optional<Sellers> findByUserId(UUID userId);

    @Query("select s from Sellers s where s.sellerId = :sellerID")
    Optional<Sellers> findBySellerID(UUID sellerID);

    @Query("select s from Sellers s where s.status = :status ")
    List<Sellers> findByStatus(SellerStatus status);

    List<Sellers> findAllBySellerIdIn(List<UUID> ids);

}

package org.reynolds.uniaffordables.modules.payment.repository;

import org.reynolds.uniaffordables.modules.payment.models.SubAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SubAccountRepository extends JpaRepository<SubAccount, UUID> {
    @Query("SELECT sa.subAccountCode FROM SubAccount sa WHERE sa.sellerId = :sellerId")
    Optional<String> findSubAccountCodeBySellerId(@Param("sellerId") UUID sellerId);
}

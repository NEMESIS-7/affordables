package org.reynolds.uniaffordables.modules.payment.repository;

import org.reynolds.uniaffordables.modules.payment.models.TransferRecipient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransferRecipientRepository extends JpaRepository<TransferRecipient, UUID> {
}

package org.reynolds.uniaffordables.modules.payment.repository;

import org.reynolds.uniaffordables.modules.order.models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
}

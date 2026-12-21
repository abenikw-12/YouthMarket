package com.youthmarket.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByTxRef(String txRef);
    Optional<Payment> findByOrderId(UUID orderId);
}

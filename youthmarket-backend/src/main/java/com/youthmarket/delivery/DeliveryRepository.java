package com.youthmarket.delivery;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryRepository extends JpaRepository<Delivery, UUID> {
    Optional<Delivery> findBySellerOrderId(UUID sellerOrderId);
    List<Delivery> findBySellerIdOrderByCreatedAtDesc(UUID sellerId);
    List<Delivery> findByDeliveryPersonIdOrderByCreatedAtDesc(UUID deliveryPersonId);
}

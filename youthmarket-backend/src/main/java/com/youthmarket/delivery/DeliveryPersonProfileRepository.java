package com.youthmarket.delivery;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryPersonProfileRepository extends JpaRepository<DeliveryPersonProfile, UUID> {
    Optional<DeliveryPersonProfile> findByUserId(UUID userId);
}

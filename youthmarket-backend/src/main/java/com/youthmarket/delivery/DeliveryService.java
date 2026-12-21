package com.youthmarket.delivery;

import com.youthmarket.common.AppException;
import com.youthmarket.order.Order;
import com.youthmarket.seller.SellerProfile;
import com.youthmarket.seller.SellerService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class DeliveryService {

    public record AssignDeliveryRequest(@NotNull UUID deliveryPersonId) {}
    public record UpdateDeliveryStatusRequest(@NotBlank String status, String notes) {}

    public record DeliveryDto(
            UUID id,
            UUID sellerOrderId,
            String sellerOrderNumber,
            String trackingCode,
            String status,
            BigDecimal deliveryFee,
            UUID deliveryPersonId,
            String recipientName,
            String recipientPhone,
            String city,
            String subCity,
            String streetAddress,
            String deliveryInstructions,
            Instant assignedAt,
            Instant pickedUpAt,
            Instant deliveredAt
    ) {}

    private static final Set<String> VALID_STATUSES = Set.of(
            "PENDING", "ASSIGNED", "ACCEPTED", "PROCESSING",
            "PICKED_UP", "IN_TRANSIT", "DELIVERED", "FAILED", "CANCELLED"
    );

    private final DeliveryRepository deliveryRepository;
    private final DeliveryStatusHistoryRepository historyRepository;
    private final DeliveryPersonProfileRepository deliveryPersonRepository;
    private final SellerService sellerService;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            DeliveryStatusHistoryRepository historyRepository,
            DeliveryPersonProfileRepository deliveryPersonRepository,
            SellerService sellerService
    ) {
        this.deliveryRepository = deliveryRepository;
        this.historyRepository = historyRepository;
        this.deliveryPersonRepository = deliveryPersonRepository;
        this.sellerService = sellerService;
    }

    public List<DeliveryDto> getSellerDeliveries(UUID sellerUserId) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(sellerUserId);
        return deliveryRepository.findBySellerIdOrderByCreatedAtDesc(seller.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public DeliveryDto assignDeliveryPerson(UUID sellerUserId, UUID deliveryId, UUID deliveryPersonId) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(sellerUserId);
        Delivery d = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new AppException("Delivery not found", HttpStatus.NOT_FOUND));
        if (!d.getSeller().getId().equals(seller.getId())) {
            throw new AppException("You do not have permission to assign this delivery", HttpStatus.FORBIDDEN);
        }

        DeliveryPersonProfile dp = deliveryPersonRepository.findById(deliveryPersonId)
                .orElseThrow(() -> new AppException("Delivery person not found", HttpStatus.NOT_FOUND));

        String prev = d.getStatus();
        d.setDeliveryPersonId(dp.getId());
        d.setStatus("ASSIGNED");
        d.setAssignedAt(Instant.now());
        Delivery saved = deliveryRepository.save(d);

        recordHistory(saved.getId(), prev, "ASSIGNED", sellerUserId, "SELLER", "Assigned to delivery person");
        return toDto(saved);
    }

    @Transactional
    public DeliveryDto updateStatusBySeller(UUID sellerUserId, UUID deliveryId, UpdateDeliveryStatusRequest req) {
        SellerProfile seller = sellerService.getApprovedSellerByUserId(sellerUserId);
        Delivery d = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new AppException("Delivery not found", HttpStatus.NOT_FOUND));
        if (!d.getSeller().getId().equals(seller.getId())) {
            throw new AppException("Forbidden", HttpStatus.FORBIDDEN);
        }
        return applyStatusUpdate(d, req.status(), req.notes(), sellerUserId, "SELLER");
    }

    public List<DeliveryDto> getAssignedDeliveries(UUID deliveryUserId) {
        DeliveryPersonProfile dp = deliveryPersonRepository.findByUserId(deliveryUserId)
                .orElseThrow(() -> new AppException("Delivery profile not found", HttpStatus.NOT_FOUND));
        return deliveryRepository.findByDeliveryPersonIdOrderByCreatedAtDesc(dp.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public DeliveryDto updateStatusByDeliveryPerson(UUID deliveryUserId, UUID deliveryId, UpdateDeliveryStatusRequest req) {
        DeliveryPersonProfile dp = deliveryPersonRepository.findByUserId(deliveryUserId)
                .orElseThrow(() -> new AppException("Delivery profile not found", HttpStatus.NOT_FOUND));
        Delivery d = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new AppException("Delivery not found", HttpStatus.NOT_FOUND));
        if (d.getDeliveryPersonId() == null || !d.getDeliveryPersonId().equals(dp.getId())) {
            throw new AppException("You can only update deliveries assigned to you", HttpStatus.FORBIDDEN);
        }
        return applyStatusUpdate(d, req.status(), req.notes(), deliveryUserId, "DELIVERY_PERSON");
    }

    private DeliveryDto applyStatusUpdate(Delivery d, String newStatus, String notes, UUID userId, String role) {
        String normalized = newStatus.toUpperCase().trim();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new AppException("Invalid delivery status: " + newStatus, HttpStatus.BAD_REQUEST);
        }
        String prev = d.getStatus();
        d.setStatus(normalized);
        if ("PICKED_UP".equals(normalized)) d.setPickedUpAt(Instant.now());
        if ("DELIVERED".equals(normalized)) d.setDeliveredAt(Instant.now());
        if ("FAILED".equals(normalized)) d.setFailureReason(notes);
        if (notes != null) d.setNotes(notes);

        Delivery saved = deliveryRepository.save(d);
        recordHistory(saved.getId(), prev, normalized, userId, role, notes);
        return toDto(saved);
    }

    private void recordHistory(UUID deliveryId, String prev, String next, UUID userId, String role, String notes) {
        DeliveryStatusHistory h = new DeliveryStatusHistory();
        h.setDeliveryId(deliveryId);
        h.setPreviousStatus(prev);
        h.setNewStatus(next);
        h.setUpdatedByUserId(userId);
        h.setUpdatedByRole(role);
        h.setNotes(notes);
        historyRepository.save(h);
    }

    private DeliveryDto toDto(Delivery d) {
        Order o = d.getSellerOrder().getOrder();
        return new DeliveryDto(
                d.getId(),
                d.getSellerOrder().getId(),
                d.getSellerOrder().getSellerOrderNumber(),
                d.getTrackingCode(),
                d.getStatus(),
                d.getDeliveryFee(),
                d.getDeliveryPersonId(),
                o.getShippingRecipientName(),
                o.getShippingPhone(),
                o.getShippingCity(),
                o.getShippingSubCity(),
                o.getShippingStreetAddress(),
                o.getDeliveryInstructions(),
                d.getAssignedAt(),
                d.getPickedUpAt(),
                d.getDeliveredAt()
        );
    }
}

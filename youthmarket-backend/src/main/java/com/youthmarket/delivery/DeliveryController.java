package com.youthmarket.delivery;

import com.youthmarket.common.ApiResponse;
import com.youthmarket.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/seller/deliveries")
    public ResponseEntity<ApiResponse<List<DeliveryService.DeliveryDto>>> sellerDeliveries(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getSellerDeliveries(principal.getId())));
    }

    @PostMapping("/seller/deliveries/{id}/assign")
    public ResponseEntity<ApiResponse<DeliveryService.DeliveryDto>> assignDelivery(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id,
            @Valid @RequestBody DeliveryService.AssignDeliveryRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Delivery person assigned",
                deliveryService.assignDeliveryPerson(principal.getId(), id, req.deliveryPersonId())));
    }

    @PutMapping("/seller/deliveries/{id}/status")
    public ResponseEntity<ApiResponse<DeliveryService.DeliveryDto>> updateSellerDeliveryStatus(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id,
            @Valid @RequestBody DeliveryService.UpdateDeliveryStatusRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Delivery status updated",
                deliveryService.updateStatusBySeller(principal.getId(), id, req)));
    }

    @GetMapping("/delivery/assigned")
    public ResponseEntity<ApiResponse<List<DeliveryService.DeliveryDto>>> assignedDeliveries(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getAssignedDeliveries(principal.getId())));
    }

    @PutMapping("/delivery/assigned/{id}/status")
    public ResponseEntity<ApiResponse<DeliveryService.DeliveryDto>> updateAssignedDeliveryStatus(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id,
            @Valid @RequestBody DeliveryService.UpdateDeliveryStatusRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Delivery status updated",
                deliveryService.updateStatusByDeliveryPerson(principal.getId(), id, req)));
    }
}

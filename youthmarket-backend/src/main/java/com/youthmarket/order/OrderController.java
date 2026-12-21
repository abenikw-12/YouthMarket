package com.youthmarket.order;

import com.youthmarket.common.ApiResponse;
import com.youthmarket.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<OrderService.OrderDto>> createOrder(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody OrderService.CheckoutRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order created", orderService.createOrderFromCart(principal.getId(), request)));
    }

    @GetMapping("/orders/my")
    public ResponseEntity<ApiResponse<List<OrderService.OrderDto>>> myOrders(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getMyOrders(principal.getId())));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<ApiResponse<OrderService.OrderDto>> getOrder(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getOrderById(principal.getId(), id)));
    }

    @GetMapping("/seller/orders")
    public ResponseEntity<ApiResponse<List<OrderService.SellerOrderDto>>> sellerOrders(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getSellerOrders(principal.getId())));
    }
}

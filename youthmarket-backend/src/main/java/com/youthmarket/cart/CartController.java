package com.youthmarket.cart;

import com.youthmarket.common.ApiResponse;
import com.youthmarket.security.CustomUserDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    public record AddCartItemRequest(@NotNull UUID productId, @Min(1) int quantity) {}
    public record UpdateCartItemRequest(@Min(0) int quantity) {}

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartService.CartDto>> getCart(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(ApiResponse.ok(cartService.getCart(principal.getId())));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartService.CartDto>> addItem(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody AddCartItemRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Item added to cart", cartService.addItem(principal.getId(), req.productId(), req.quantity())));
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<ApiResponse<CartService.CartDto>> updateItem(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCartItemRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Cart updated", cartService.updateItemQuantity(principal.getId(), id, req.quantity())));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<ApiResponse<CartService.CartDto>> removeItem(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Item removed", cartService.removeItem(principal.getId(), id)));
    }
}

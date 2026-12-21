package com.youthmarket.payment;

import com.youthmarket.common.ApiResponse;
import com.youthmarket.security.CustomUserDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    public record InitChapaRequest(@NotNull UUID orderId) {}

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/chapa/initialize")
    public ResponseEntity<ApiResponse<PaymentService.PaymentInitResponse>> initializeChapa(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody InitChapaRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Payment initialized",
                paymentService.initializeChapaPayment(principal.getId(), req.orderId())));
    }

    @GetMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<PaymentService.PaymentVerifyResponse>> verify(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.verifyPayment(id)));
    }

    @PostMapping("/chapa/webhook")
    public ResponseEntity<ApiResponse<Void>> webhook(@RequestBody Map<String, Object> payload) {
        Object txRef = payload.get("tx_ref");
        if (txRef != null) {
            paymentService.handleWebhook(txRef.toString(), payload.toString());
        }
        return ResponseEntity.ok(ApiResponse.ok("Webhook processed", null));
    }
}

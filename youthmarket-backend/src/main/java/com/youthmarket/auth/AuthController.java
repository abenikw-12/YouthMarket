package com.youthmarket.auth;

import com.youthmarket.common.ApiResponse;
import com.youthmarket.seller.SellerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final SellerService sellerService;

    public AuthController(AuthService authService, SellerService sellerService) {
        this.authService = authService;
        this.sellerService = sellerService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> registerCustomer(
            @Valid @RequestBody AuthDtos.RegisterRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Customer registered successfully", authService.registerCustomer(request)));
    }

    @PostMapping("/register/seller")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> registerSeller(
            @Valid @RequestBody AuthDtos.SellerRegisterRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Seller application submitted for admin approval", sellerService.registerSeller(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> login(
            @Valid @RequestBody AuthDtos.LoginRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Login successful", authService.login(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthDtos.AuthResponse>> refresh(
            @Valid @RequestBody AuthDtos.RefreshTokenRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Token refreshed", authService.refreshToken(request)));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.ok("If an account exists for " + email + ", a reset link has been sent.", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword() {
        return ResponseEntity.ok(ApiResponse.ok("Password reset endpoint ready", null));
    }
}

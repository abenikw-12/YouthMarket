package com.youthmarket.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 150)
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Valid email is required")
            String email,

            String phone,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password
    ) {}

    public record SellerRegisterRequest(
            @NotBlank(message = "Full name is required") String fullName,
            @NotBlank(message = "Email is required") @Email String email,
            String phone,
            @NotBlank(message = "Password is required") @Size(min = 6, max = 100) String password,
            @NotBlank(message = "Business name is required") String businessName,
            String businessLicenseNumber,
            String tinNumber,
            String nationalIdNumber,
            @NotBlank(message = "Business phone is required") String businessPhone,
            @NotBlank(message = "Business address is required") String businessAddress,
            String city,
            String subCity
    ) {}

    public record DeliveryRegisterRequest(
            @NotBlank(message = "Full name is required") String fullName,
            @NotBlank(message = "Email is required") @Email String email,
            @NotBlank(message = "Phone is required") String phone,
            @NotBlank(message = "Password is required") @Size(min = 6, max = 100) String password,
            String nationalIdNumber,
            String vehicleType,
            String plateNumber,
            String city,
            String subCity
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email String email,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record RefreshTokenRequest(
            @NotBlank(message = "Refresh token is required") String refreshToken
    ) {}

    public record UserSummaryDto(
            UUID id,
            String fullName,
            String email,
            String phone,
            String avatarUrl,
            List<String> roles,
            String sellerApprovalStatus
    ) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            UserSummaryDto user
    ) {}
}

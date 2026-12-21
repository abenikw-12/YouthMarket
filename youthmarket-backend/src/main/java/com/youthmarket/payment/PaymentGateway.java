package com.youthmarket.payment;

import java.math.BigDecimal;

public interface PaymentGateway {

    record InitializeRequest(
            String txRef,
            BigDecimal amount,
            String currency,
            String email,
            String fullName,
            String callbackUrl,
            String returnUrl
    ) {}

    record InitializeResult(
            boolean success,
            String checkoutUrl,
            String rawResponse
    ) {}

    record VerifyResult(
            boolean verified,
            String status,
            String providerReference,
            String rawResponse
    ) {}

    InitializeResult initializePayment(InitializeRequest request);
    VerifyResult verifyPayment(String txRef);
}

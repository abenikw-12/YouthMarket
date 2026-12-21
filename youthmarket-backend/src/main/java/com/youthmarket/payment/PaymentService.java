package com.youthmarket.payment;

import com.youthmarket.commission.Commission;
import com.youthmarket.commission.CommissionRepository;
import com.youthmarket.common.AppException;
import com.youthmarket.order.Order;
import com.youthmarket.order.OrderRepository;
import com.youthmarket.order.SellerOrder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {

    public record PaymentInitResponse(UUID paymentId, String txRef, String checkoutUrl, String status) {}
    public record PaymentVerifyResponse(UUID paymentId, String txRef, String status, String orderPaymentStatus) {}

    private final PaymentRepository paymentRepository;
    private final PaymentTransactionRepository txRepository;
    private final OrderRepository orderRepository;
    private final CommissionRepository commissionRepository;
    private final PaymentGateway paymentGateway;

    @Value("${app.chapa.callback-url}")
    private String callbackUrl;

    @Value("${app.chapa.return-url}")
    private String returnUrl;

    public PaymentService(
            PaymentRepository paymentRepository,
            PaymentTransactionRepository txRepository,
            OrderRepository orderRepository,
            CommissionRepository commissionRepository,
            PaymentGateway paymentGateway
    ) {
        this.paymentRepository = paymentRepository;
        this.txRepository = txRepository;
        this.orderRepository = orderRepository;
        this.commissionRepository = commissionRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public PaymentInitResponse initializeChapaPayment(UUID customerId, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException("Order not found", HttpStatus.NOT_FOUND));
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new AppException("Forbidden", HttpStatus.FORBIDDEN);
        }
        if ("PAID".equals(order.getPaymentStatus())) {
            throw new AppException("Order is already paid", HttpStatus.BAD_REQUEST);
        }

        String txRef = "YM-TX-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setTxRef(txRef);
        payment.setAmount(order.getTotalAmount());
        payment.setCurrency(order.getCurrency());
        payment.setStatus("PENDING");

        PaymentGateway.InitializeResult result = paymentGateway.initializePayment(
                new PaymentGateway.InitializeRequest(
                        txRef,
                        order.getTotalAmount(),
                        order.getCurrency(),
                        order.getCustomer().getEmail(),
                        order.getCustomer().getFullName(),
                        callbackUrl,
                        returnUrl + "?tx_ref=" + txRef
                )
        );

        payment.setCheckoutUrl(result.checkoutUrl());
        Payment saved = paymentRepository.save(payment);

        logTx(saved.getId(), "INITIALIZE", result.success() ? "PENDING" : "FAILED", result.rawResponse());
        return new PaymentInitResponse(saved.getId(), saved.getTxRef(), saved.getCheckoutUrl(), saved.getStatus());
    }

    @Transactional
    public PaymentVerifyResponse verifyPayment(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new AppException("Payment not found", HttpStatus.NOT_FOUND));

        if ("SUCCESS".equals(payment.getStatus())) {
            return new PaymentVerifyResponse(payment.getId(), payment.getTxRef(), payment.getStatus(), payment.getOrder().getPaymentStatus());
        }

        PaymentGateway.VerifyResult verifyResult = paymentGateway.verifyPayment(payment.getTxRef());
        logTx(payment.getId(), "VERIFY", verifyResult.verified() ? "SUCCESS" : "FAILED", verifyResult.rawResponse());

        if (verifyResult.verified()) {
            markPaymentAsPaid(payment, verifyResult.providerReference());
        }

        return new PaymentVerifyResponse(payment.getId(), payment.getTxRef(), payment.getStatus(), payment.getOrder().getPaymentStatus());
    }

    @Transactional
    public void handleWebhook(String txRef, String rawPayload) {
        Payment payment = paymentRepository.findByTxRef(txRef)
                .orElseThrow(() -> new AppException("Payment not found for txRef: " + txRef, HttpStatus.NOT_FOUND));

        logTx(payment.getId(), "WEBHOOK", "RECEIVED", rawPayload);

        if ("SUCCESS".equals(payment.getStatus())) {
            return; // Idempotent: prevent duplicate payment processing
        }

        PaymentGateway.VerifyResult verifyResult = paymentGateway.verifyPayment(txRef);
        if (verifyResult.verified()) {
            markPaymentAsPaid(payment, verifyResult.providerReference());
        }
    }

    private void markPaymentAsPaid(Payment payment, String providerRef) {
        payment.setStatus("SUCCESS");
        payment.setProviderReference(providerRef);
        payment.setVerifiedAt(Instant.now());
        paymentRepository.save(payment);

        Order order = payment.getOrder();
        order.setPaymentStatus("PAID");
        order.setOverallStatus("CONFIRMED");
        orderRepository.save(order);

        for (SellerOrder so : order.getSellerOrders()) {
            if (!commissionRepository.existsBySellerOrderId(so.getId())) {
                Commission c = new Commission();
                c.setSellerOrder(so);
                c.setSeller(so.getSeller());
                c.setGrossProductAmount(so.getSubtotalAmount());
                c.setDeliveryFeeExcluded(so.getDeliveryFee());
                c.setCommissionRate(so.getCommissionRate());
                c.setCommissionAmount(so.getCommissionAmount());
                c.setSellerNetAmount(so.getSellerNetAmount());
                commissionRepository.save(c);
            }
        }
    }

    private void logTx(UUID paymentId, String eventType, String status, String rawPayload) {
        PaymentTransaction tx = new PaymentTransaction();
        tx.setPaymentId(paymentId);
        tx.setEventType(eventType);
        tx.setStatus(status);
        tx.setRawPayload(rawPayload);
        txRepository.save(tx);
    }
}

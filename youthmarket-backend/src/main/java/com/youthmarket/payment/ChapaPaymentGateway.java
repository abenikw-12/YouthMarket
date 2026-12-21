package com.youthmarket.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class ChapaPaymentGateway implements PaymentGateway {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${app.chapa.secret-key}")
    private String secretKey;

    @Value("${app.chapa.base-url:https://api.chapa.co/v1}")
    private String baseUrl;

    public ChapaPaymentGateway(ObjectMapper objectMapper) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
    }

    @Override
    public InitializeResult initializePayment(InitializeRequest request) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("amount", request.amount().toPlainString());
            body.put("currency", request.currency());
            body.put("email", request.email());
            body.put("first_name", request.fullName());
            body.put("tx_ref", request.txRef());
            body.put("callback_url", request.callbackUrl());
            body.put("return_url", request.returnUrl());

            String response = restClient.post()
                    .uri(baseUrl + "/transaction/initialize")
                    .header("Authorization", "Bearer " + secretKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            String status = root.path("status").asText("");
            String checkoutUrl = root.path("data").path("checkout_url").asText(null);
            return new InitializeResult("success".equalsIgnoreCase(status) && checkoutUrl != null, checkoutUrl, response);
        } catch (Exception ex) {
            return new InitializeResult(false, null, ex.getMessage());
        }
    }

    @Override
    public VerifyResult verifyPayment(String txRef) {
        try {
            String response = restClient.get()
                    .uri(baseUrl + "/transaction/verify/" + txRef)
                    .header("Authorization", "Bearer " + secretKey)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            String status = root.path("status").asText("");
            String dataStatus = root.path("data").path("status").asText("");
            String ref = root.path("data").path("reference").asText(null);
            boolean verified = "success".equalsIgnoreCase(status) && "success".equalsIgnoreCase(dataStatus);
            return new VerifyResult(verified, dataStatus, ref, response);
        } catch (Exception ex) {
            return new VerifyResult(false, "FAILED", null, ex.getMessage());
        }
    }
}

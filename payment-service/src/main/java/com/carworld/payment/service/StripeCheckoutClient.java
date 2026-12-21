package com.carworld.payment.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class StripeCheckoutClient {
    private static final Logger log = LoggerFactory.getLogger(StripeCheckoutClient.class);

    private final RestClient client;
    private final String successUrl;
    private final String cancelUrl;

    public StripeCheckoutClient(@Value("${stripe.secret-key}") String secretKey,
                                @Value("${payment.success-url}") String successUrl,
                                @Value("${payment.cancel-url}") String cancelUrl) {
        this.client = RestClient.builder().baseUrl("https://api.stripe.com/v1")
                .defaultHeader("Authorization", "Bearer " + secretKey).build();
        this.successUrl = successUrl;
        this.cancelUrl = cancelUrl;
    }

    public Session create(UUID orderId, long amountMinor, String currency) {
        log.info("Requesting Stripe Checkout Session for order {} in {}", orderId, currency);
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("mode", "payment");
        form.add("success_url", successUrl);
        form.add("cancel_url", cancelUrl);
        form.add("client_reference_id", orderId.toString());
        form.add("metadata[order_id]", orderId.toString());
        form.add("line_items[0][quantity]", "1");
        form.add("line_items[0][price_data][currency]", currency.toLowerCase());
        form.add("line_items[0][price_data][unit_amount]", Long.toString(amountMinor));
        form.add("line_items[0][price_data][product_data][name]", "CarWorld vehicle order " + orderId);

        StripeSession response;
        try {
            response = client.post().uri("/checkout/sessions")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(StripeSession.class);
        } catch (RuntimeException ex) {
            log.error("Stripe Checkout Session request failed for order {}", orderId, ex);
            throw ex;
        }

        if (response == null || response.id() == null || response.url() == null) {
            log.error("Stripe returned an incomplete Checkout Session for order {}", orderId);
            throw new IllegalStateException("Stripe returned an incomplete Checkout Session");
        }

        log.info("Stripe created Checkout Session {} for order {}", response.id(), orderId);
        return new Session(response.id(), response.url());
    }

    public record Session(String id, String url) {
    }

    private record StripeSession(String id, String url) {
    }
}

package com.makemytrip.demo.services;

import com.makemytrip.demo.models.Booking;
import com.makemytrip.demo.models.PaymentMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

// Handles Razorpay TEST mode orders and signature checks.
// Falls back to a clearly labelled Demo payment when no test keys are configured.
@Service
public class PaymentService {

    private static final String TEST_KEY_PREFIX = "rzp_test_";
    private static final URI RAZORPAY_ORDERS_URI = URI.create("https://api.razorpay.com/v1/orders");

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String keyId;
    private final String keySecret;
    private final PaymentMode mode;

    public PaymentService(
            ObjectMapper objectMapper,
            @Value("${app.razorpay.key-id:}") String keyId,
            @Value("${app.razorpay.key-secret:}") String keySecret
    ) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.keyId = keyId == null ? "" : keyId.trim();
        this.keySecret = keySecret == null ? "" : keySecret.trim();

        if (this.keyId.isEmpty() && this.keySecret.isEmpty()) {
            this.mode = PaymentMode.DEMO;
        } else if (this.keyId.isEmpty() || this.keySecret.isEmpty()) {
            throw new IllegalStateException(
                    "Set both RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET, or leave both empty for Demo payment.");
        } else if (!this.keyId.startsWith(TEST_KEY_PREFIX)) {
            throw new IllegalStateException(
                    "Only Razorpay TEST keys starting with rzp_test_ are allowed.");
        } else {
            this.mode = PaymentMode.RAZORPAY_TEST;
        }
    }

    public PaymentMode getMode() {
        return mode;
    }

    public String getLabel() {
        return mode == PaymentMode.RAZORPAY_TEST ? "Razorpay Test Mode" : "Demo payment";
    }

    public String getPublicKeyId() {
        return mode == PaymentMode.RAZORPAY_TEST ? keyId : null;
    }

    public long toPaise(BigDecimal amount) {
        return amount.movePointRight(2).longValueExact();
    }

    public String createOrderId(Booking booking) {
        if (mode == PaymentMode.DEMO) {
            return "demo_order_" + shortId();
        }
        return createRazorpayOrder(booking);
    }

    public String newDemoPaymentId() {
        return "demo_pay_" + shortId();
    }

    public boolean verifySignature(String orderId, String paymentId, String providedSignature) {
        if (mode != PaymentMode.RAZORPAY_TEST
                || orderId == null || paymentId == null || providedSignature == null) {
            return false;
        }
        String expected = computeHmacHex(orderId + "|" + paymentId, keySecret);
        // Constant-time comparison prevents attackers from guessing a signature byte by byte.
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                providedSignature.trim().toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }

    public static String computeHmacHex(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Could not compute payment signature", ex);
        }
    }

    private String createRazorpayOrder(Booking booking) {
        try {
            String auth = Base64.getEncoder()
                    .encodeToString((keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));
            String json = objectMapper.writeValueAsString(Map.of(
                    "amount", toPaise(booking.getTotalAmount()),
                    "currency", "INR",
                    "receipt", booking.getReference()
            ));
            HttpRequest request = HttpRequest.newBuilder(RAZORPAY_ORDERS_URI)
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Basic " + auth)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Could not start Razorpay test payment order");
            }
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode idNode = root.get("id");
            if (idNode == null || idNode.asString().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Razorpay test order response did not include an order id");
            }
            return idNode.asString();
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not reach Razorpay test API");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not reach Razorpay test API");
        }
    }

    private String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}

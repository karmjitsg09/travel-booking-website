package com.makemytrip.demo.services;

import com.makemytrip.demo.models.PaymentMode;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentServiceTests {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void emptyKeysUseDemoPaymentMode() {
        PaymentService service = new PaymentService(objectMapper, "", "");
        assertThat(service.getMode()).isEqualTo(PaymentMode.DEMO);
        assertThat(service.getLabel()).isEqualTo("Demo payment");
        assertThat(service.getPublicKeyId()).isNull();
    }

    @Test
    void refusesLiveRazorpayKey() {
        assertThatThrownBy(() -> new PaymentService(objectMapper, "rzp_live_123456", "secret"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("rzp_test_");
    }

    @Test
    void refusesWhenOnlyOneRazorpayKeyIsSet() {
        assertThatThrownBy(() -> new PaymentService(objectMapper, "rzp_test_123456", ""))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("both");
    }

    @Test
    void verifiesValidSignatureAndRejectsWrongSignature() {
        String secret = "test_secret_abc";
        PaymentService service = new PaymentService(objectMapper, "rzp_test_123456", secret);

        String orderId = "order_test_1";
        String paymentId = "pay_test_1";
        String validSig = PaymentService.computeHmacHex(orderId + "|" + paymentId, secret);

        assertThat(service.verifySignature(orderId, paymentId, validSig)).isTrue();
        assertThat(service.verifySignature(orderId, paymentId, "wrong_signature")).isFalse();
        assertThat(service.verifySignature(orderId, "pay_other", validSig)).isFalse();
    }
}

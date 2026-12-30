package com.makemytrip.demo;

import com.makemytrip.demo.models.Booking;
import com.makemytrip.demo.models.BookingStatus;
import com.makemytrip.demo.models.BookingType;
import com.makemytrip.demo.models.PaymentMode;
import com.makemytrip.demo.models.PaymentStatus;
import com.makemytrip.demo.models.Users;
import com.makemytrip.demo.repositaries.BookingAtomicRepositary;
import com.makemytrip.demo.repositaries.BookingRepositary;
import com.makemytrip.demo.repositaries.FlightInventoryRepositary;
import com.makemytrip.demo.repositaries.FlightRepositary;
import com.makemytrip.demo.repositaries.HotelRepositary;
import com.makemytrip.demo.repositaries.HotelSearchRepositary;
import com.makemytrip.demo.repositaries.RoomInventoryRepositary;
import com.makemytrip.demo.repositaries.UserRepositary;
import com.makemytrip.demo.services.JwtService;
import com.makemytrip.demo.services.PaymentService;
import com.mongodb.client.MongoClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.razorpay.key-id=rzp_test_mock_key",
        "app.razorpay.key-secret=mock_test_secret_123"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RazorpayPaymentTests {

    private static final String TEST_SECRET = "mock_test_secret_123";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private MongoClient mongoClient;
    @MockitoBean
    private UserRepositary userRepositary;
    @MockitoBean
    private FlightRepositary flightRepositary;
    @MockitoBean
    private FlightInventoryRepositary flightInventory;
    @MockitoBean
    private HotelRepositary hotelRepositary;
    @MockitoBean
    private HotelSearchRepositary hotelSearch;
    @MockitoBean
    private RoomInventoryRepositary roomInventory;
    @MockitoBean
    private BookingRepositary bookingRepositary;
    @MockitoBean
    private BookingAtomicRepositary bookingAtomic;

    private Booking pendingBooking;

    @BeforeEach
    void setUp() {
        pendingBooking = new Booking();
        pendingBooking.setId("b-rzp-1");
        pendingBooking.setReference("MMT-20990101-AAAABBBB");
        pendingBooking.setUserId("user-a");
        pendingBooking.setType(BookingType.FLIGHT);
        pendingBooking.setTotalAmount(new BigDecimal("5600.00"));
        pendingBooking.setStatus(BookingStatus.PENDING);
        pendingBooking.setPaymentStatus(PaymentStatus.PENDING);
        pendingBooking.setPaymentMode(PaymentMode.RAZORPAY_TEST);
        pendingBooking.setPaymentOrderId("order_rzp_1");
        pendingBooking.setCreatedAt(Instant.now());
        pendingBooking.setHoldExpiresAt(Instant.now().plusSeconds(600));

        when(bookingRepositary.findByIdAndUserId("b-rzp-1", "user-a"))
                .thenReturn(Optional.of(pendingBooking));
    }

    @Test
    void wrongPaymentSignatureIsRejectedAndBookingStaysPending() throws Exception {
        String body = """
                {
                  "razorpayOrderId": "order_rzp_1",
                  "razorpayPaymentId": "pay_rzp_1",
                  "razorpaySignature": "totally_wrong_signature"
                }
                """;

        mockMvc.perform(post("/bookings/b-rzp-1/payments/confirm")
                        .header("Authorization", token("user-a"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid payment signature"));

        verify(bookingAtomic, never()).confirmBookingAtomically(anyString(), anyString(), any(), anyString());
    }

    @Test
    void validPaymentSignatureConfirmsBooking() throws Exception {
        String signature = PaymentService.computeHmacHex("order_rzp_1|pay_rzp_1", TEST_SECRET);
        when(bookingAtomic.confirmBookingAtomically(anyString(), anyString(), any(), anyString()))
                .thenAnswer(i -> {
                    pendingBooking.setStatus(BookingStatus.CONFIRMED);
                    pendingBooking.setPaymentStatus(PaymentStatus.PAID);
                    pendingBooking.setPaymentId(i.getArgument(3));
                    return Optional.of(pendingBooking);
                });

        String body = """
                {
                  "razorpayOrderId": "order_rzp_1",
                  "razorpayPaymentId": "pay_rzp_1",
                  "razorpaySignature": "%s"
                }
                """.formatted(signature);

        mockMvc.perform(post("/bookings/b-rzp-1/payments/confirm")
                        .header("Authorization", token("user-a"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentStatus").value("PAID"))
                .andExpect(jsonPath("$.paymentId").value("pay_rzp_1"));
    }

    private String token(String userId) {
        return "Bearer " + jwtService.generateToken(new Users(userId, "Asha", "Patel", "a@example.com", "x", "USER", null));
    }
}

package com.makemytrip.demo.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "Bookings")
public class Booking {
    @Id
    private String id;
    private String reference;
    private String userId;
    private BookingType type;

    // Flight fields (used when type == FLIGHT)
    private String flightId;
    private String flightNumber;
    private String airline;
    private String fromCode;
    private String toCode;
    private Instant departureTime;
    private Instant arrivalTime;
    private CabinType cabinType;
    private int seatCount;

    // Hotel fields (used when type == HOTEL)
    private String hotelId;
    private String hotelName;
    private String city;
    private String roomTypeName;
    private String roomKey;
    private int roomCount;
    // ISO yyyy-MM-dd strings so hotel dates never shift across time zones.
    private String checkIn;
    private String checkOut;
    private int guestCount;

    private List<Traveller> travellers = new ArrayList<>();
    private PriceBreakdown priceBreakdown;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal totalAmount;

    private BookingStatus status = BookingStatus.PENDING;
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    private PaymentMode paymentMode;
    private String paymentOrderId;
    private String paymentId;
    private Instant paidAt;

    private Instant createdAt;
    private Instant holdExpiresAt;
    private Instant expiredAt;

    // Ensures seats or rooms are returned to inventory at most once.
    private boolean inventoryReleased;
}

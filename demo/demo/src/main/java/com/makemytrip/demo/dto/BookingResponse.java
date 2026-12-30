package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.Booking;
import com.makemytrip.demo.models.BookingStatus;
import com.makemytrip.demo.models.BookingType;
import com.makemytrip.demo.models.CabinType;
import com.makemytrip.demo.models.PaymentMode;
import com.makemytrip.demo.models.PaymentStatus;
import com.makemytrip.demo.models.PriceBreakdown;
import com.makemytrip.demo.models.Traveller;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BookingResponse(
        String id,
        String reference,
        String userId,
        BookingType type,
        String flightId,
        String flightNumber,
        String airline,
        String fromCode,
        String toCode,
        Instant departureTime,
        Instant arrivalTime,
        CabinType cabinType,
        int seatCount,
        String hotelId,
        String hotelName,
        String city,
        String roomTypeName,
        int roomCount,
        String checkIn,
        String checkOut,
        int guestCount,
        List<Traveller> travellers,
        PriceBreakdown priceBreakdown,
        BigDecimal totalAmount,
        BookingStatus status,
        PaymentStatus paymentStatus,
        PaymentMode paymentMode,
        String paymentOrderId,
        String paymentId,
        Instant paidAt,
        Instant createdAt,
        Instant holdExpiresAt
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(), b.getReference(), b.getUserId(), b.getType(),
                b.getFlightId(), b.getFlightNumber(), b.getAirline(),
                b.getFromCode(), b.getToCode(), b.getDepartureTime(), b.getArrivalTime(),
                b.getCabinType(), b.getSeatCount(),
                b.getHotelId(), b.getHotelName(), b.getCity(), b.getRoomTypeName(),
                b.getRoomCount(), b.getCheckIn(), b.getCheckOut(), b.getGuestCount(),
                b.getTravellers(), b.getPriceBreakdown(), b.getTotalAmount(),
                b.getStatus(), b.getPaymentStatus(), b.getPaymentMode(),
                b.getPaymentOrderId(), b.getPaymentId(), b.getPaidAt(),
                b.getCreatedAt(), b.getHoldExpiresAt()
        );
    }
}

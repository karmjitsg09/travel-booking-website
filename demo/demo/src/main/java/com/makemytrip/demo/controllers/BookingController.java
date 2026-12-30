package com.makemytrip.demo.controllers;

import com.makemytrip.demo.dto.BookingResponse;
import com.makemytrip.demo.dto.ConfirmPaymentRequest;
import com.makemytrip.demo.dto.FlightBookingRequest;
import com.makemytrip.demo.dto.HotelBookingRequest;
import com.makemytrip.demo.dto.PageResponse;
import com.makemytrip.demo.dto.PaymentStartResponse;
import com.makemytrip.demo.services.BookingServices;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingServices bookingServices;

    public BookingController(BookingServices bookingServices) {
        this.bookingServices = bookingServices;
    }

    @PostMapping("/flights")
    public ResponseEntity<BookingResponse> bookFlight(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody FlightBookingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingServices.createFlightBooking(jwt.getSubject(), request));
    }

    @PostMapping("/hotels")
    public ResponseEntity<BookingResponse> bookHotel(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody HotelBookingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingServices.createHotelBooking(jwt.getSubject(), request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<BookingResponse>> listMine(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(bookingServices.listMine(jwt.getSubject(), page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getMine(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id
    ) {
        return ResponseEntity.ok(bookingServices.getMine(jwt.getSubject(), id));
    }

    @PostMapping("/{id}/payments/start")
    public ResponseEntity<PaymentStartResponse> startPayment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id
    ) {
        return ResponseEntity.ok(bookingServices.startPayment(jwt.getSubject(), id));
    }

    @PostMapping("/{id}/payments/confirm")
    public ResponseEntity<BookingResponse> confirmPayment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id,
            @RequestBody(required = false) ConfirmPaymentRequest request
    ) {
        ConfirmPaymentRequest safeRequest = request != null
                ? request
                : new ConfirmPaymentRequest(null, null, null, null);
        return ResponseEntity.ok(bookingServices.confirmPayment(jwt.getSubject(), id, safeRequest));
    }
}

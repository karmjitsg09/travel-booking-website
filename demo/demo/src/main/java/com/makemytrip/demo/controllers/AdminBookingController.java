package com.makemytrip.demo.controllers;

import com.makemytrip.demo.dto.AdminBookingSearchRequest;
import com.makemytrip.demo.dto.BookingResponse;
import com.makemytrip.demo.dto.PageResponse;
import com.makemytrip.demo.services.BookingServices;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    private final BookingServices bookingServices;

    public AdminBookingController(BookingServices bookingServices) {
        this.bookingServices = bookingServices;
    }

    @GetMapping
    public ResponseEntity<PageResponse<BookingResponse>> list(@Valid @ModelAttribute AdminBookingSearchRequest request) {
        return ResponseEntity.ok(bookingServices.listAdmin(request));
    }
}

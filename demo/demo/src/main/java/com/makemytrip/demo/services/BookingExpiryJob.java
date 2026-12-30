package com.makemytrip.demo.services;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

// Runs in the background to expire unpaid bookings after the 10-minute hold.
@Component
public class BookingExpiryJob {

    private final BookingServices bookingServices;

    public BookingExpiryJob(BookingServices bookingServices) {
        this.bookingServices = bookingServices;
    }

    @Scheduled(fixedDelayString = "${app.booking.expiry-check-ms:30000}")
    public void releaseExpiredHolds() {
        bookingServices.expireOverdueBookings(Instant.now());
    }
}

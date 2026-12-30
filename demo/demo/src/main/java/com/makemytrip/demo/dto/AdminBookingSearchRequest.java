package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.BookingStatus;
import com.makemytrip.demo.models.BookingType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AdminBookingSearchRequest(
        BookingStatus status,
        BookingType type,

        @Min(value = 0, message = "Page cannot be negative")
        @Max(value = 1000, message = "Page is too large")
        Integer page,

        @Min(value = 1, message = "Size must be at least 1")
        @Max(value = 50, message = "Size must be at most 50")
        Integer size
) {
    public AdminBookingSearchRequest {
        page = page == null ? 0 : page;
        size = size == null ? 10 : size;
    }
}

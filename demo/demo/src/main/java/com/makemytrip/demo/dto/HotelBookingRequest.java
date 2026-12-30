package com.makemytrip.demo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

// User id, price, total and status are intentionally absent: the server sets them all.
public record HotelBookingRequest(
        @NotBlank(message = "Hotel id is required")
        String hotelId,

        @NotBlank(message = "Room type name is required")
        String roomTypeName,

        @NotNull(message = "Check-in date is required")
        LocalDate checkIn,

        @NotNull(message = "Check-out date is required")
        LocalDate checkOut,

        @NotNull(message = "Room count is required")
        @Min(value = 1, message = "Book at least 1 room")
        @Max(value = 10, message = "Book at most 10 rooms at once")
        Integer roomCount,

        @NotEmpty(message = "At least one traveller is required")
        @Size(max = 30, message = "At most 30 travellers are allowed")
        List<@Valid @NotNull(message = "Traveller details are required") TravellerRequest> travellers
) {
}

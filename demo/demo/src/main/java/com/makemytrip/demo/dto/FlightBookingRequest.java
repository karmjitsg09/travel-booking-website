package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.CabinType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// User id, price, total and status are intentionally absent: the server sets them all.
public record FlightBookingRequest(
        @NotBlank(message = "Flight id is required")
        String flightId,

        @NotNull(message = "Cabin type is required")
        CabinType cabinType,

        @NotNull(message = "Seat count is required")
        @Min(value = 1, message = "Book at least 1 seat")
        @Max(value = 9, message = "Book at most 9 seats at once")
        Integer seatCount,

        @NotEmpty(message = "At least one traveller is required")
        @Size(max = 9, message = "At most 9 travellers are allowed")
        List<@Valid @NotNull(message = "Traveller details are required") TravellerRequest> travellers
) {
}

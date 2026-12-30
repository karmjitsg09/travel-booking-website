package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.CabinType;
import com.makemytrip.demo.models.FlightStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

// What an admin sends to create or update a flight.
public record FlightRequest(
        @NotBlank(message = "Flight number is required") @Size(max = 10, message = "Flight number is too long")
        String flightNumber,

        @NotBlank(message = "Airline is required") @Size(max = 60, message = "Airline is too long")
        String airline,

        @NotNull(message = "From airport is required") @Pattern(regexp = "[A-Za-z]{3}", message = "Use a 3-letter airport code")
        String fromCode,

        @NotBlank(message = "From city is required") @Size(max = 60, message = "City is too long")
        String fromCity,

        @NotNull(message = "To airport is required") @Pattern(regexp = "[A-Za-z]{3}", message = "Use a 3-letter airport code")
        String toCode,

        @NotBlank(message = "To city is required") @Size(max = 60, message = "City is too long")
        String toCity,

        @NotNull(message = "Departure time is required")
        Instant departureTime,

        @NotNull(message = "Arrival time is required")
        Instant arrivalTime,

        FlightStatus status,

        @NotEmpty(message = "Add at least one cabin")
        List<@Valid @NotNull CabinRequest> cabins
) {
    public record CabinRequest(
            @NotNull(message = "Cabin type is required")
            CabinType type,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "1", message = "Price must be at least 1")
            @Digits(integer = 8, fraction = 2, message = "Use at most 2 decimal places")
            BigDecimal price,

            @Min(value = 1, message = "Add at least 1 seat")
            @Max(value = 600, message = "Too many seats")
            int totalSeats
    ) {
    }
}

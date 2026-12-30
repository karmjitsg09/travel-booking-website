package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.CabinType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

// Filters from the URL, for example /flights?from=DEL&to=BOM&date=2027-01-15
public record FlightSearchRequest(
        @Pattern(regexp = "[A-Za-z]{3}", message = "Use a 3-letter airport code, for example DEL")
        String from,

        @Pattern(regexp = "[A-Za-z]{3}", message = "Use a 3-letter airport code, for example BOM")
        String to,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate date,

        @Min(value = 1, message = "At least 1 passenger is required")
        @Max(value = 9, message = "At most 9 passengers can travel in one booking")
        Integer passengers,

        CabinType cabin,

        @DecimalMin(value = "0", message = "Price cannot be negative")
        BigDecimal minPrice,

        @DecimalMin(value = "0", message = "Price cannot be negative")
        BigDecimal maxPrice,

        @Pattern(regexp = "departure|price_asc|price_desc", message = "Sort by departure, price_asc or price_desc")
        String sort,

        @Min(value = 0, message = "Page cannot be negative")
        @Max(value = 1000, message = "Page is too large")
        Integer page,

        @Min(value = 1, message = "Size must be at least 1")
        @Max(value = 50, message = "Size must be at most 50")
        Integer size
) {
    public FlightSearchRequest {
        passengers = passengers == null ? 1 : passengers;
        sort = sort == null ? "departure" : sort;
        page = page == null ? 0 : page;
        size = size == null ? 10 : size;
    }
}

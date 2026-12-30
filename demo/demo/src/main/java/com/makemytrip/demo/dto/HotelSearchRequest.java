package com.makemytrip.demo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HotelSearchRequest(
        @Size(max = 60, message = "City must be at most 60 characters")
        String city,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate checkIn,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate checkOut,

        @Min(value = 1, message = "At least 1 guest is required")
        @Max(value = 10, message = "At most 10 guests can share one room")
        Integer guests,

        @DecimalMin(value = "0", message = "Price cannot be negative")
        BigDecimal minPrice,

        @DecimalMin(value = "0", message = "Price cannot be negative")
        BigDecimal maxPrice,

        @Min(value = 1, message = "Stars must be from 1 to 5")
        @Max(value = 5, message = "Stars must be from 1 to 5")
        Integer stars,

        @Pattern(regexp = "price_asc|price_desc|stars", message = "Sort by price_asc, price_desc or stars")
        String sort,

        @Min(value = 0, message = "Page cannot be negative")
        @Max(value = 1000, message = "Page is too large")
        Integer page,

        @Min(value = 1, message = "Size must be at least 1")
        @Max(value = 50, message = "Size must be at most 50")
        Integer size
) {
    public HotelSearchRequest {
        guests = guests == null ? 1 : guests;
        sort = sort == null ? "price_asc" : sort;
        page = page == null ? 0 : page;
        size = size == null ? 10 : size;
    }
}

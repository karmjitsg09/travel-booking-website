package com.makemytrip.demo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

// What an admin sends to create or update a hotel.
public record HotelRequest(
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name is too long")
        String name,

        @NotBlank(message = "City is required") @Size(max = 60, message = "City is too long")
        String city,

        @NotBlank(message = "Address is required") @Size(max = 200, message = "Address is too long")
        String address,

        @Size(max = 2000, message = "Description is too long")
        String description,

        @Min(value = 1, message = "Stars must be from 1 to 5") @Max(value = 5, message = "Stars must be from 1 to 5")
        int starRating,

        @Size(max = 30, message = "Too many amenities")
        List<@NotBlank String> amenities,

        @Size(max = 20, message = "Too many images")
        List<@NotBlank String> images,

        @NotEmpty(message = "Add at least one room type")
        List<@Valid @NotNull RoomTypeRequest> roomTypes
) {
    public record RoomTypeRequest(
            @NotBlank(message = "Room name is required") @Size(max = 60, message = "Room name is too long")
            String name,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "1", message = "Price must be at least 1")
            @Digits(integer = 8, fraction = 2, message = "Use at most 2 decimal places")
            BigDecimal pricePerNight,

            @Min(value = 1, message = "Room must fit at least 1 guest") @Max(value = 10, message = "Capacity is too large")
            int capacity,

            @Min(value = 1, message = "Add at least 1 room") @Max(value = 1000, message = "Too many rooms")
            int totalRooms,

            @Size(max = 20, message = "Too many images")
            List<@NotBlank String> images
    ) {
    }
}

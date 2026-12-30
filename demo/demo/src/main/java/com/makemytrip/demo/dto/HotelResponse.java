package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.Hotel;
import com.makemytrip.demo.models.RoomType;

import java.math.BigDecimal;
import java.util.List;

public record HotelResponse(
        String id,
        String name,
        String city,
        String address,
        String description,
        int starRating,
        List<String> amenities,
        List<String> images,
        BigDecimal lowestPrice,
        List<RoomType> roomTypes,
        boolean active
) {
    public static HotelResponse from(Hotel h) {
        return new HotelResponse(
                h.getId(), h.getName(), h.getCity(), h.getAddress(), h.getDescription(), h.getStarRating(),
                h.getAmenities(), h.getImages(), h.getLowestPrice(), h.getRoomTypes(), h.isActive()
        );
    }
}

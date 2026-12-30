package com.makemytrip.demo.services;

import com.makemytrip.demo.dto.HotelRequest;
import com.makemytrip.demo.dto.HotelResponse;
import com.makemytrip.demo.dto.HotelSearchRequest;
import com.makemytrip.demo.dto.PageResponse;
import com.makemytrip.demo.models.Hotel;
import com.makemytrip.demo.models.RoomType;
import com.makemytrip.demo.repositaries.FlightSearchRepositary;
import com.makemytrip.demo.repositaries.HotelRepositary;
import com.makemytrip.demo.repositaries.HotelSearchRepositary;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class HotelServices {

    private static final int MAX_NIGHTS = 30;

    private final HotelRepositary hotelRepositary;
    private final HotelSearchRepositary hotelSearch;

    public HotelServices(HotelRepositary hotelRepositary, HotelSearchRepositary hotelSearch) {
        this.hotelRepositary = hotelRepositary;
        this.hotelSearch = hotelSearch;
    }

    public PageResponse<HotelResponse> search(HotelSearchRequest request) {
        checkDates(request.checkIn(), request.checkOut());
        if (request.minPrice() != null && request.maxPrice() != null
                && request.minPrice().compareTo(request.maxPrice()) > 0) {
            throw badRequest("Minimum price cannot be more than maximum price");
        }
        List<HotelResponse> items = hotelSearch.find(request).stream().map(HotelResponse::from).toList();
        return PageResponse.of(items, request.page(), request.size(), hotelSearch.count(request));
    }

    public HotelResponse getPublic(String id) {
        Hotel hotel = findOrThrow(id);
        if (!hotel.isActive()) {
            throw notFound();
        }
        return HotelResponse.from(hotel);
    }

    public HotelResponse create(HotelRequest request) {
        return save(copy(request, new Hotel()));
    }

    public HotelResponse update(String id, HotelRequest request) {
        return save(copy(request, findOrThrow(id)));
    }

    public HotelResponse setActive(String id, boolean active) {
        Hotel hotel = findOrThrow(id);
        hotel.setActive(active);
        return save(hotel);
    }

    private void checkDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null && checkOut == null) {
            return;
        }
        if (checkIn == null || checkOut == null) {
            throw badRequest("Choose both check-in and check-out dates");
        }
        if (checkIn.isBefore(LocalDate.now(FlightSearchRepositary.INDIA))) {
            throw badRequest("Check-in date cannot be in the past");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw badRequest("Check-out date must be after check-in date");
        }
        if (checkOut.isAfter(checkIn.plusDays(MAX_NIGHTS))) {
            throw badRequest("A stay can be at most " + MAX_NIGHTS + " nights");
        }
    }

    private Hotel copy(HotelRequest request, Hotel hotel) {
        Set<String> names = new HashSet<>();
        List<RoomType> rooms = request.roomTypes().stream().map(room -> {
            if (!names.add(room.name().trim().toLowerCase(Locale.ROOT))) {
                throw badRequest("Each room type needs a different name");
            }
            return new RoomType(room.name().trim(), room.pricePerNight(), room.capacity(),
                    room.totalRooms(), orEmpty(room.images()));
        }).toList();

        hotel.setName(request.name().trim());
        hotel.setCity(request.city().trim());
        hotel.setCityKey(request.city().trim().toLowerCase(Locale.ROOT));
        hotel.setAddress(request.address().trim());
        hotel.setDescription(request.description());
        hotel.setStarRating(request.starRating());
        hotel.setAmenities(orEmpty(request.amenities()));
        hotel.setImages(orEmpty(request.images()));
        hotel.setRoomTypes(rooms);
        hotel.setLowestPrice(rooms.stream().map(RoomType::getPricePerNight).min(BigDecimal::compareTo).orElseThrow());
        return hotel;
    }

    private List<String> orEmpty(List<String> values) {
        return values == null ? List.of() : values;
    }

    private HotelResponse save(Hotel hotel) {
        try {
            return HotelResponse.from(hotelRepositary.save(hotel));
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This city already has a hotel with that name");
        }
    }

    private Hotel findOrThrow(String id) {
        return hotelRepositary.findById(id).orElseThrow(this::notFound);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found");
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}

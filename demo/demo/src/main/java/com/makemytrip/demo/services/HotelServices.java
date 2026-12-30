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
import com.makemytrip.demo.repositaries.RoomInventoryRepositary;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class HotelServices {

    static final int MAX_NIGHTS = 30;

    private final HotelRepositary hotelRepositary;
    private final HotelSearchRepositary hotelSearch;
    private final RoomInventoryRepositary roomInventory;

    public HotelServices(
            HotelRepositary hotelRepositary,
            HotelSearchRepositary hotelSearch,
            RoomInventoryRepositary roomInventory
    ) {
        this.hotelRepositary = hotelRepositary;
        this.hotelSearch = hotelSearch;
        this.roomInventory = roomInventory;
    }

    public PageResponse<HotelResponse> search(HotelSearchRequest request) {
        checkDates(request.checkIn(), request.checkOut());
        if (request.minPrice() != null && request.maxPrice() != null
                && request.minPrice().compareTo(request.maxPrice()) > 0) {
            throw badRequest("Minimum price cannot be more than maximum price");
        }
        if (request.checkIn() == null) {
            List<HotelResponse> items = hotelSearch.find(request).stream().map(HotelResponse::from).toList();
            return PageResponse.of(items, request.page(), request.size(), hotelSearch.count(request));
        }

        List<Hotel> matching = hotelSearch.findAllMatching(request);
        List<String> nights = stayNights(request.checkIn(), request.checkOut());
        List<String> hotelIds = matching.stream().map(Hotel::getId).toList();
        Map<String, Integer> maxBooked = roomInventory.findMaxBookedRooms(hotelIds, nights);

        List<HotelResponse> availableHotels = new ArrayList<>();
        for (Hotel hotel : matching) {
            List<RoomType> openRooms = hotel.getRoomTypes().stream()
                    .filter(room -> maxBooked.getOrDefault(
                            hotel.getId() + "|" + roomKey(room.getName()), 0) < room.getTotalRooms())
                    .toList();
            boolean hasMatchingRoom = openRooms.stream().anyMatch(room -> roomMatches(room, request));
            if (hasMatchingRoom) {
                // Show the cheapest room that is really free, not one that is sold out.
                BigDecimal lowestOpenPrice = openRooms.stream().map(RoomType::getPricePerNight)
                        .min(BigDecimal::compareTo).orElseThrow();
                availableHotels.add(new HotelResponse(
                        hotel.getId(), hotel.getName(), hotel.getCity(), hotel.getAddress(),
                        hotel.getDescription(), hotel.getStarRating(), hotel.getAmenities(),
                        hotel.getImages(), lowestOpenPrice, openRooms, hotel.isActive()
                ));
            }
        }

        if (request.sort().equals("price_asc")) {
            availableHotels.sort(Comparator.comparing(HotelResponse::lowestPrice));
        } else if (request.sort().equals("price_desc")) {
            availableHotels.sort(Comparator.comparing(HotelResponse::lowestPrice).reversed());
        }

        int from = Math.min(request.page() * request.size(), availableHotels.size());
        int to = Math.min(from + request.size(), availableHotels.size());
        return PageResponse.of(availableHotels.subList(from, to), request.page(), request.size(), availableHotels.size());
    }

    static List<String> stayNights(LocalDate checkIn, LocalDate checkOut) {
        List<String> nights = new ArrayList<>();
        for (LocalDate day = checkIn; day.isBefore(checkOut); day = day.plusDays(1)) {
            nights.add(day.toString());
        }
        return nights;
    }

    static String roomKey(String roomName) {
        return roomName.trim().toLowerCase(Locale.ROOT);
    }

    private boolean roomMatches(RoomType room, HotelSearchRequest request) {
        if (room.getCapacity() < request.guests()) {
            return false;
        }
        if (request.minPrice() != null && room.getPricePerNight().compareTo(request.minPrice()) < 0) {
            return false;
        }
        return request.maxPrice() == null || room.getPricePerNight().compareTo(request.maxPrice()) <= 0;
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

    static void checkDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null && checkOut == null) {
            return;
        }
        if (checkIn == null || checkOut == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose both check-in and check-out dates");
        }
        if (checkIn.isBefore(LocalDate.now(FlightSearchRepositary.INDIA))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-in date cannot be in the past");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-out date must be after check-in date");
        }
        if (checkOut.isAfter(checkIn.plusDays(MAX_NIGHTS))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A stay can be at most " + MAX_NIGHTS + " nights");
        }
    }

    private Hotel copy(HotelRequest request, Hotel hotel) {
        Set<String> names = new HashSet<>();
        List<RoomType> rooms = request.roomTypes().stream().map(room -> {
            if (!names.add(roomKey(room.name()))) {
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

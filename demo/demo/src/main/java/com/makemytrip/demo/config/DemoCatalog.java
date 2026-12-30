package com.makemytrip.demo.config;

import com.makemytrip.demo.models.Cabin;
import com.makemytrip.demo.models.CabinType;
import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.Hotel;
import com.makemytrip.demo.models.RoomType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Made-up airlines and hotels in real Indian cities. Nothing here is a real offer.
public final class DemoCatalog {

    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

    private record Route(String fromCode, String fromCity, String toCode, String toCity, int minutes, int price) {
    }

    private record Airline(String name, String code) {
    }

    private static final List<Route> ROUTES = List.of(
            new Route("DEL", "Delhi", "BOM", "Mumbai", 130, 4800),
            new Route("DEL", "Delhi", "BLR", "Bengaluru", 165, 5600),
            new Route("DEL", "Delhi", "GOI", "Goa", 155, 5900),
            new Route("BOM", "Mumbai", "BLR", "Bengaluru", 105, 3600),
            new Route("BOM", "Mumbai", "GOI", "Goa", 75, 2900),
            new Route("BLR", "Bengaluru", "MAA", "Chennai", 60, 2400),
            new Route("BLR", "Bengaluru", "HYD", "Hyderabad", 75, 2700),
            new Route("MAA", "Chennai", "CCU", "Kolkata", 140, 4900),
            new Route("HYD", "Hyderabad", "DEL", "Delhi", 135, 5100),
            new Route("CCU", "Kolkata", "DEL", "Delhi", 140, 5000)
    );

    private static final List<Airline> AIRLINES = List.of(
            new Airline("Nilgagan Air", "NLG"),
            new Airline("Kitewing Airways", "KTW"),
            new Airline("Mayura Connect", "MYR")
    );

    // Morning, afternoon and evening
    private static final List<LocalTime> TIMES = List.of(
            LocalTime.of(6, 15), LocalTime.of(12, 40), LocalTime.of(18, 5)
    );

    private DemoCatalog() {
    }

    // The same day always gives the same flights, so running it again never makes different copies.
    public static List<Flight> flights(LocalDate firstDay, int days) {
        List<Flight> flights = new ArrayList<>();
        for (int day = 0; day < days; day++) {
            LocalDate date = firstDay.plusDays(day);
            for (int r = 0; r < ROUTES.size(); r++) {
                Route route = ROUTES.get(r);
                for (int slot = 0; slot < TIMES.size(); slot++) {
                    int number = r * 6 + slot;
                    flights.add(flight(route.fromCode(), route.fromCity(), route.toCode(), route.toCity(),
                            route, number, slot, date));
                    flights.add(flight(route.toCode(), route.toCity(), route.fromCode(), route.fromCity(),
                            route, number + 3, slot, date));
                }
            }
        }
        return flights;
    }

    private static Flight flight(String fromCode, String fromCity, String toCode, String toCity,
                                 Route route, int number, int slot, LocalDate date) {
        Airline airline = AIRLINES.get(number % AIRLINES.size());
        // Small differences by route, so flights do not all leave at the same minute
        LocalTime time = TIMES.get(slot).plusMinutes((number % 7) * 10L);
        Instant departure = date.atTime(time).atZone(INDIA).toInstant();
        BigDecimal economy = BigDecimal.valueOf(route.price() + (number % 5) * 175L).setScale(2);

        Flight flight = new Flight();
        flight.setFlightNumber(airline.code() + (101 + number));
        flight.setAirline(airline.name());
        flight.setFromCode(fromCode);
        flight.setFromCity(fromCity);
        flight.setToCode(toCode);
        flight.setToCity(toCity);
        flight.setDepartureTime(departure);
        flight.setArrivalTime(departure.plusSeconds(route.minutes() * 60L));
        flight.setBasePrice(economy);
        flight.setCabins(List.of(
                new Cabin(CabinType.ECONOMY, economy, 120, 120),
                new Cabin(CabinType.PREMIUM_ECONOMY, economy.add(new BigDecimal("1800.00")), 24, 24),
                new Cabin(CabinType.BUSINESS, economy.multiply(new BigDecimal("3")).setScale(2), 12, 12)
        ));
        return flight;
    }

    public static List<Hotel> hotels() {
        return List.of(
                hotel("Sagar Lehar Resort", "Goa", "14 Palm Grove Road, North Goa", 5, 8200, "beach", "Beachfront rooms with a pool and sea views."),
                hotel("Coconut Lane Stay", "Goa", "7 Lantern Street, South Goa", 3, 2600, "beach", "A relaxed stay a short walk from the beach."),
                hotel("The Harbour Lantern", "Mumbai", "22 Seaside Avenue, Mumbai", 5, 9400, "city", "City hotel close to the waterfront and business areas."),
                hotel("Metro Nest Mumbai", "Mumbai", "88 Station Link Road, Mumbai", 3, 3100, "city", "Simple, clean rooms close to public transport."),
                hotel("Chandni Court Hotel", "Delhi", "5 Garden Circle, New Delhi", 4, 5200, "city", "Comfortable rooms near markets and monuments."),
                hotel("Rajpath Budget Inn", "Delhi", "31 Lake View Lane, New Delhi", 2, 1700, "city", "Good value rooms for short trips."),
                hotel("Garden Byte Hotel", "Bengaluru", "12 Jacaranda Road, Bengaluru", 4, 4900, "city", "Quiet garden hotel with fast Wi-Fi and work desks."),
                hotel("Pearl Minar Suites", "Hyderabad", "9 Old City Road, Hyderabad", 4, 4400, "city", "Spacious suites close to the old city."),
                hotel("Marina Breeze Hotel", "Chennai", "3 Shoreline Street, Chennai", 4, 4300, "beach", "Bright rooms near the seafront."),
                hotel("Howrah Heritage House", "Kolkata", "18 Riverbank Lane, Kolkata", 3, 2900, "city", "A restored townhouse near the river."),
                hotel("Pine Ridge Retreat", "Manali", "2 Orchard Hill, Manali", 4, 5600, "hills", "Mountain views, warm rooms and a fireplace lounge.")
        );
    }

    private static Hotel hotel(String name, String city, String address, int stars, int price,
                               String scene, String description) {
        BigDecimal standard = BigDecimal.valueOf(price).setScale(2);
        List<String> amenities = new ArrayList<>(List.of("Free Wi-Fi", "Air conditioning", "Daily cleaning"));
        if (stars >= 3) {
            amenities.add("Breakfast available");
        }
        if (stars >= 4) {
            amenities.addAll(List.of("Restaurant", "Gym"));
        }
        if (stars == 5) {
            amenities.addAll(List.of("Swimming pool", "Spa"));
        }

        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setCity(city);
        hotel.setCityKey(city.toLowerCase(Locale.ROOT));
        hotel.setAddress(address);
        hotel.setDescription(description);
        hotel.setStarRating(stars);
        hotel.setAmenities(amenities);
        hotel.setImages(List.of("/images/hotels/" + scene + ".svg"));
        hotel.setLowestPrice(standard);
        hotel.setRoomTypes(List.of(
                new RoomType("Standard", standard, 2, 20, List.of("/images/hotels/room-standard.svg")),
                new RoomType("Deluxe", standard.multiply(new BigDecimal("1.4")).setScale(2), 3, 10,
                        List.of("/images/hotels/room-deluxe.svg")),
                new RoomType("Family Suite", standard.multiply(new BigDecimal("2.2")).setScale(2), 5, 4,
                        List.of("/images/hotels/room-suite.svg"))
        ));
        return hotel;
    }
}

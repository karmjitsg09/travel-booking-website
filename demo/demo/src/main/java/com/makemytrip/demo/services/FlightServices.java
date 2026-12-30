package com.makemytrip.demo.services;

import com.makemytrip.demo.dto.FlightRequest;
import com.makemytrip.demo.dto.FlightResponse;
import com.makemytrip.demo.dto.FlightSearchRequest;
import com.makemytrip.demo.dto.PageResponse;
import com.makemytrip.demo.models.Cabin;
import com.makemytrip.demo.models.CabinType;
import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.FlightStatus;
import com.makemytrip.demo.repositaries.FlightInventoryRepositary;
import com.makemytrip.demo.repositaries.FlightRepositary;
import com.makemytrip.demo.repositaries.FlightSearchRepositary;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class FlightServices {

    private final FlightRepositary flightRepositary;
    private final FlightSearchRepositary flightSearch;
    private final FlightInventoryRepositary flightInventory;

    public FlightServices(
            FlightRepositary flightRepositary,
            FlightSearchRepositary flightSearch,
            FlightInventoryRepositary flightInventory
    ) {
        this.flightRepositary = flightRepositary;
        this.flightSearch = flightSearch;
        this.flightInventory = flightInventory;
    }

    public PageResponse<FlightResponse> search(FlightSearchRequest request) {
        if (request.date() != null && request.date().isBefore(LocalDate.now(FlightSearchRepositary.INDIA))) {
            throw badRequest("Travel date cannot be in the past");
        }
        if (request.from() != null && request.from().equalsIgnoreCase(request.to())) {
            throw badRequest("From and to airports must be different");
        }
        if (request.minPrice() != null && request.maxPrice() != null
                && request.minPrice().compareTo(request.maxPrice()) > 0) {
            throw badRequest("Minimum price cannot be more than maximum price");
        }
        List<FlightResponse> items = flightSearch.find(request).stream().map(FlightResponse::from).toList();
        return PageResponse.of(items, request.page(), request.size(), flightSearch.count(request));
    }

    public FlightResponse getPublic(String id) {
        Flight flight = findOrThrow(id);
        if (!flight.isActive()) {
            throw notFound();
        }
        return FlightResponse.from(flight);
    }

    public FlightResponse create(FlightRequest request) {
        if (!request.departureTime().isAfter(Instant.now())) {
            throw badRequest("Departure time must be in the future");
        }
        return save(copy(request, new Flight()));
    }

    public FlightResponse update(String id, FlightRequest request) {
        Flight existing = findOrThrow(id);
        List<Cabin> expectedCabins = existing.getCabins().stream()
                .map(c -> new Cabin(c.getType(), c.getPrice(), c.getTotalSeats(), c.getAvailableSeats()))
                .toList();
        // Copy into a new object so the loaded flight is not mutated before the atomic update runs.
        Flight draft = new Flight();
        draft.setId(existing.getId());
        draft.setActive(existing.isActive());
        draft.setStatus(existing.getStatus());
        draft.setCabins(expectedCabins);
        Flight edited = copy(request, draft);
        try {
            Flight updated = flightInventory.updateFlightIfSeatsUnchanged(id, edited, expectedCabins)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "Seats changed while you were editing this flight. Please reload and try again."));
            return FlightResponse.from(updated);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This flight number already has a flight at that time");
        }
    }

    public FlightResponse setActive(String id, boolean active) {
        Flight updated = flightInventory.setActive(id, active).orElseThrow(this::notFound);
        return FlightResponse.from(updated);
    }

    private Flight copy(FlightRequest request, Flight flight) {
        if (request.fromCode().equalsIgnoreCase(request.toCode())) {
            throw badRequest("From and to airports must be different");
        }
        if (!request.arrivalTime().isAfter(request.departureTime())) {
            throw badRequest("Arrival time must be after departure time");
        }
        flight.setFlightNumber(request.flightNumber().trim().toUpperCase(Locale.ROOT));
        flight.setAirline(request.airline().trim());
        flight.setFromCode(request.fromCode().toUpperCase(Locale.ROOT));
        flight.setFromCity(request.fromCity().trim());
        flight.setToCode(request.toCode().toUpperCase(Locale.ROOT));
        flight.setToCity(request.toCity().trim());
        flight.setDepartureTime(request.departureTime());
        flight.setArrivalTime(request.arrivalTime());
        if (request.status() != null) {
            flight.setStatus(request.status());
        } else if (flight.getStatus() == null) {
            flight.setStatus(FlightStatus.SCHEDULED);
        }

        List<Cabin> cabins = buildCabins(request.cabins(), flight.getCabins());
        flight.setCabins(cabins);
        flight.setBasePrice(cabins.stream().map(Cabin::getPrice).min(BigDecimal::compareTo).orElseThrow());
        return flight;
    }

    // Seats already sold stay sold: changing the total never gives them back.
    private List<Cabin> buildCabins(List<FlightRequest.CabinRequest> requested, List<Cabin> current) {
        Set<CabinType> used = EnumSet.noneOf(CabinType.class);
        List<Cabin> result = new ArrayList<>();
        for (FlightRequest.CabinRequest cabin : requested) {
            if (!used.add(cabin.type())) {
                throw badRequest("Each cabin type can be added only once");
            }
            int sold = soldSeats(current, cabin.type());
            if (cabin.totalSeats() < sold) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        sold + " seats are already sold in " + cabin.type());
            }
            result.add(new Cabin(cabin.type(), cabin.price(), cabin.totalSeats(), cabin.totalSeats() - sold));
        }
        for (Cabin old : current) {
            if (!used.contains(old.getType()) && soldSeats(current, old.getType()) > 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Cannot remove " + old.getType() + " because seats are already sold");
            }
        }
        return result;
    }

    private int soldSeats(List<Cabin> cabins, CabinType type) {
        return cabins.stream().filter(c -> c.getType() == type)
                .mapToInt(c -> c.getTotalSeats() - c.getAvailableSeats()).sum();
    }

    private FlightResponse save(Flight flight) {
        try {
            return FlightResponse.from(flightRepositary.save(flight));
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This flight number already has a flight at that time");
        }
    }

    private Flight findOrThrow(String id) {
        return flightRepositary.findById(id).orElseThrow(this::notFound);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Flight not found");
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}

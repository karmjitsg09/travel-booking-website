package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.Cabin;
import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.FlightStatus;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public record FlightResponse(
        String id,
        String flightNumber,
        String airline,
        String fromCode,
        String fromCity,
        String toCode,
        String toCity,
        Instant departureTime,
        Instant arrivalTime,
        long durationMinutes,
        BigDecimal basePrice,
        int totalSeats,
        int availableSeats,
        List<Cabin> cabins,
        FlightStatus status,
        boolean active
) {
    public static FlightResponse from(Flight f) {
        return new FlightResponse(
                f.getId(), f.getFlightNumber(), f.getAirline(),
                f.getFromCode(), f.getFromCity(), f.getToCode(), f.getToCity(),
                f.getDepartureTime(), f.getArrivalTime(),
                Duration.between(f.getDepartureTime(), f.getArrivalTime()).toMinutes(),
                f.getBasePrice(),
                f.getCabins().stream().mapToInt(Cabin::getTotalSeats).sum(),
                f.getCabins().stream().mapToInt(Cabin::getAvailableSeats).sum(),
                f.getCabins(), f.getStatus(), f.isActive()
        );
    }
}

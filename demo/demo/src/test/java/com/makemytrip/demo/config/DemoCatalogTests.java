package com.makemytrip.demo.config;

import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.Hotel;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DemoCatalogTests {

    @Test
    void demoFlightsAreUniqueAndValid() {
        List<Flight> flights = DemoCatalog.flights(LocalDate.of(2027, 1, 1), 45);
        assertThat(flights).hasSize(2700);
        assertThat(flights.stream().map(f -> f.getFlightNumber() + f.getDepartureTime()).distinct()).hasSize(2700);
        assertThat(flights).allSatisfy(f -> {
            assertThat(f.getArrivalTime()).isAfter(f.getDepartureTime());
            assertThat(f.getFromCode()).isNotEqualTo(f.getToCode());
            assertThat(f.getBasePrice()).isEqualByComparingTo(f.getCabins().get(0).getPrice());
        });
    }

    @Test
    void sameDayAlwaysGivesTheSameFlights() {
        LocalDate day = LocalDate.of(2027, 1, 5);
        assertThat(DemoCatalog.flights(day, 1)).isEqualTo(DemoCatalog.flights(day.minusDays(1), 2).subList(60, 120));
    }

    @Test
    void demoHotelsAreUnique() {
        List<Hotel> hotels = DemoCatalog.hotels();
        assertThat(hotels.stream().map(h -> h.getCityKey() + h.getName()).distinct()).hasSize(hotels.size());
        assertThat(hotels).allSatisfy(h -> assertThat(h.getRoomTypes()).hasSize(3));
    }
}

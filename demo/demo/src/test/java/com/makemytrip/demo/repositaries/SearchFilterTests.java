package com.makemytrip.demo.repositaries;

import com.makemytrip.demo.dto.FlightSearchRequest;
import com.makemytrip.demo.dto.HotelSearchRequest;
import com.makemytrip.demo.models.CabinType;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

// Checks the exact filters sent to MongoDB, without needing a database.
class SearchFilterTests {

    private static final Instant NOW = Instant.parse("2027-01-10T06:00:00Z");

    @Test
    void flightDateMeansADayInIndia() {
        Document filter = flightFilter(LocalDate.of(2027, 1, 15));
        Document time = filter.get("departureTime", Document.class);
        assertThat(time.get("$gte")).isEqualTo(Instant.parse("2027-01-14T18:30:00Z"));
        assertThat(time.get("$lt")).isEqualTo(Instant.parse("2027-01-15T18:30:00Z"));
    }

    @Test
    void todaysSearchHidesFlightsThatAlreadyLeft() {
        Document time = flightFilter(LocalDate.of(2027, 1, 10)).get("departureTime", Document.class);
        assertThat(time.get("$gte")).isEqualTo(NOW);
    }

    @Test
    void oneCabinMustMatchSeatsTypeAndPriceTogether() {
        Document filter = flightFilter(LocalDate.of(2027, 1, 15));
        assertThat(filter.get("fromCode")).isEqualTo("DEL");
        assertThat(filter.get("active")).isEqualTo(true);
        Document cabin = filter.get("cabins", Document.class).get("$elemMatch", Document.class);
        assertThat(cabin.get("availableSeats", Document.class).get("$gte")).isEqualTo(3);
        assertThat(cabin.get("type")).isEqualTo(CabinType.BUSINESS);
        assertThat(cabin.get("price", Document.class).get("$gte")).isEqualTo(new Decimal128(new BigDecimal("1000")));
        assertThat(cabin.get("price", Document.class).get("$lte")).isEqualTo(new Decimal128(new BigDecimal("20000")));
    }

    @Test
    void hotelFiltersIgnoreCapitalsAndMatchOneRoom() {
        Document filter = HotelSearchRepositary.filters(new HotelSearchRequest(
                " GOA ", null, null, 4, null, new BigDecimal("9000"), 3, null, null, null)).getCriteriaObject();
        assertThat(filter.get("cityKey")).isEqualTo("goa");
        assertThat(filter.get("starRating", Document.class).get("$gte")).isEqualTo(3);
        Document room = filter.get("roomTypes", Document.class).get("$elemMatch", Document.class);
        assertThat(room.get("capacity", Document.class).get("$gte")).isEqualTo(4);
        assertThat(room.get("pricePerNight", Document.class).get("$lte")).isEqualTo(new Decimal128(new BigDecimal("9000")));
    }

    private Document flightFilter(LocalDate date) {
        return FlightSearchRepositary.filters(new FlightSearchRequest("del", "bom", date, 3, CabinType.BUSINESS,
                new BigDecimal("1000"), new BigDecimal("20000"), null, null, null), NOW).getCriteriaObject();
    }
}

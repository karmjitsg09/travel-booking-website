package com.makemytrip.demo.repositaries;

import com.makemytrip.demo.dto.FlightSearchRequest;
import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.FlightStatus;
import org.bson.types.Decimal128;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

// Builds the flight search. Only the filters the visitor used are added.
@Repository
public class FlightSearchRepositary {

    // A travel date means a day in India, not a day in UTC.
    public static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

    private final MongoTemplate mongoTemplate;

    public FlightSearchRepositary(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<Flight> find(FlightSearchRequest request) {
        Query query = new Query(filters(request, Instant.now()))
                .with(PageRequest.of(request.page(), request.size(), sort(request.sort())));
        return mongoTemplate.find(query, Flight.class);
    }

    public long count(FlightSearchRequest request) {
        return mongoTemplate.count(new Query(filters(request, Instant.now())), Flight.class);
    }

    static Criteria filters(FlightSearchRequest request, Instant now) {
        Criteria criteria = Criteria.where("active").is(true)
                .and("status").in(FlightStatus.SCHEDULED, FlightStatus.DELAYED);

        if (request.from() != null) {
            criteria = criteria.and("fromCode").is(request.from().toUpperCase(Locale.ROOT));
        }
        if (request.to() != null) {
            criteria = criteria.and("toCode").is(request.to().toUpperCase(Locale.ROOT));
        }

        // Flights that have already left are never shown.
        if (request.date() == null) {
            criteria = criteria.and("departureTime").gt(now);
        } else {
            Instant dayStart = request.date().atStartOfDay(INDIA).toInstant();
            Instant dayEnd = request.date().plusDays(1).atStartOfDay(INDIA).toInstant();
            criteria = criteria.and("departureTime").gte(dayStart.isAfter(now) ? dayStart : now).lt(dayEnd);
        }

        // elemMatch: one single cabin must have the seats, the type and the price.
        Criteria cabin = Criteria.where("availableSeats").gte(request.passengers());
        if (request.cabin() != null) {
            cabin = cabin.and("type").is(request.cabin());
        }
        if (request.minPrice() != null || request.maxPrice() != null) {
            cabin = cabin.and("price");
            if (request.minPrice() != null) {
                cabin = cabin.gte(new Decimal128(request.minPrice()));
            }
            if (request.maxPrice() != null) {
                cabin = cabin.lte(new Decimal128(request.maxPrice()));
            }
        }
        return criteria.and("cabins").elemMatch(cabin);
    }

    // The id comes last so equal prices never repeat or go missing between pages.
    static Sort sort(String sort) {
        Sort chosen = switch (sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "basePrice");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "basePrice");
            default -> Sort.by(Sort.Direction.ASC, "departureTime");
        };
        return chosen.and(Sort.by("id"));
    }
}

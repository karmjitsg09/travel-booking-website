package com.makemytrip.demo.repositaries;

import com.makemytrip.demo.dto.HotelSearchRequest;
import com.makemytrip.demo.models.Hotel;
import org.bson.types.Decimal128;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;

@Repository
public class HotelSearchRepositary {

    private final MongoTemplate mongoTemplate;

    public HotelSearchRepositary(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public List<Hotel> find(HotelSearchRequest request) {
        Query query = new Query(filters(request))
                .with(PageRequest.of(request.page(), request.size(), sort(request.sort())));
        return mongoTemplate.find(query, Hotel.class);
    }

    public long count(HotelSearchRequest request) {
        return mongoTemplate.count(new Query(filters(request)), Hotel.class);
    }

    public List<Hotel> findAllMatching(HotelSearchRequest request) {
        Query query = new Query(filters(request)).with(sort(request.sort()));
        return mongoTemplate.find(query, Hotel.class);
    }

    static Criteria filters(HotelSearchRequest request) {
        Criteria criteria = Criteria.where("active").is(true);

        if (request.city() != null && !request.city().isBlank()) {
            criteria = criteria.and("cityKey").is(request.city().trim().toLowerCase(Locale.ROOT));
        }
        if (request.stars() != null) {
            criteria = criteria.and("starRating").gte(request.stars());
        }

        // One single room type must fit the guests and the price.
        // Rooms already booked for these dates are handled when bookings are added.
        Criteria room = Criteria.where("capacity").gte(request.guests());
        if (request.minPrice() != null || request.maxPrice() != null) {
            room = room.and("pricePerNight");
            if (request.minPrice() != null) {
                room = room.gte(new Decimal128(request.minPrice()));
            }
            if (request.maxPrice() != null) {
                room = room.lte(new Decimal128(request.maxPrice()));
            }
        }
        return criteria.and("roomTypes").elemMatch(room);
    }

    static Sort sort(String sort) {
        Sort chosen = switch (sort) {
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "lowestPrice");
            case "stars" -> Sort.by(Sort.Direction.DESC, "starRating");
            default -> Sort.by(Sort.Direction.ASC, "lowestPrice");
        };
        return chosen.and(Sort.by("id"));
    }
}

package com.makemytrip.demo.config;

import com.makemytrip.demo.models.Booking;
import com.makemytrip.demo.models.RoomNightInventory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

// Indexes keep booking lists, hold expiry checks, and room availability lookups fast.
@Component
@Order(2)
@ConditionalOnProperty("app.mongo.create-indexes")
public class BookingIndexSetup implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BookingIndexSetup.class);

    private final MongoTemplate mongoTemplate;

    public BookingIndexSetup(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            // Every booking reference must be unique.
            mongoTemplate.indexOps(Booking.class).createIndex(new Index()
                    .on("reference", Direction.ASC).unique());
            // "My bookings" sorted newest first.
            mongoTemplate.indexOps(Booking.class).createIndex(new Index()
                    .on("userId", Direction.ASC).on("createdAt", Direction.DESC));
            // Expiry job finding unpaid PENDING holds quickly.
            mongoTemplate.indexOps(Booking.class).createIndex(new Index()
                    .on("status", Direction.ASC).on("holdExpiresAt", Direction.ASC));
            // Admin booking list sorted newest first.
            mongoTemplate.indexOps(Booking.class).createIndex(new Index()
                    .on("createdAt", Direction.DESC));
            // Hotel search checking booked rooms for a hotel and date range.
            mongoTemplate.indexOps(RoomNightInventory.class).createIndex(new Index()
                    .on("hotelId", Direction.ASC).on("roomKey", Direction.ASC).on("night", Direction.ASC));
        } catch (DataAccessException ex) {
            log.error("Could not create booking and room inventory indexes. Check the database connection.", ex);
        }
    }
}

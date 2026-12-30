package com.makemytrip.demo.config;

import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.Hotel;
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

// Indexes let MongoDB find results without reading every flight or hotel.
@Component
@Order(1)
@ConditionalOnProperty("app.mongo.create-indexes")
public class CatalogIndexSetup implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogIndexSetup.class);

    private final MongoTemplate mongoTemplate;

    public CatalogIndexSetup(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            // The main search: from, to and date
            mongoTemplate.indexOps(Flight.class).createIndex(new Index()
                    .on("fromCode", Direction.ASC).on("toCode", Direction.ASC).on("departureTime", Direction.ASC));
            // Browsing upcoming flights without choosing a route
            mongoTemplate.indexOps(Flight.class).createIndex(new Index().on("departureTime", Direction.ASC));
            // The same flight cannot be added twice for the same time
            mongoTemplate.indexOps(Flight.class).createIndex(new Index()
                    .on("flightNumber", Direction.ASC).on("departureTime", Direction.ASC).unique());
            // Hotels in one city, sorted by price
            mongoTemplate.indexOps(Hotel.class).createIndex(new Index()
                    .on("cityKey", Direction.ASC).on("lowestPrice", Direction.ASC));
            // One city cannot have two hotels with the same name
            mongoTemplate.indexOps(Hotel.class).createIndex(new Index()
                    .on("cityKey", Direction.ASC).on("name", Direction.ASC).unique());
        } catch (DataAccessException ex) {
            log.error("Could not create the flight and hotel indexes. Check the database connection.", ex);
        }
    }
}

package com.makemytrip.demo.repositaries;

import com.makemytrip.demo.models.Cabin;
import com.makemytrip.demo.models.CabinType;
import com.makemytrip.demo.models.Flight;
import com.makemytrip.demo.models.FlightStatus;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Atomic flight updates: never overwrites seats taken by a booking at the same moment.
// Does not rely on @Version, so existing flights without a version field keep working.
@Repository
public class FlightInventoryRepositary {

    private final MongoTemplate mongoTemplate;

    public FlightInventoryRepositary(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // One atomic MongoDB update: checks availableSeats >= seats and subtracts them in one step.
    public boolean tryReserveSeats(String flightId, CabinType cabinType, int seats) {
        Query query = new Query(Criteria.where("_id").is(flightId)
                .and("active").is(true)
                .and("status").in(FlightStatus.SCHEDULED, FlightStatus.DELAYED)
                .and("cabins").elemMatch(Criteria.where("type").is(cabinType)
                        .and("availableSeats").gte(seats)));
        Update update = new Update().inc("cabins.$.availableSeats", -seats);
        Flight updated = mongoTemplate.findAndModify(
                query, update, FindAndModifyOptions.options().returnNew(true), Flight.class);
        return updated != null;
    }

    public void releaseSeats(String flightId, CabinType cabinType, int seats) {
        Query query = new Query(Criteria.where("_id").is(flightId)
                .and("cabins.type").is(cabinType));
        Update update = new Update().inc("cabins.$.availableSeats", seats);
        mongoTemplate.updateFirst(query, update, Flight.class);
    }

    // Changes only the active flag, so concurrent bookings are never touched.
    public Optional<Flight> setActive(String flightId, boolean active) {
        Query query = new Query(Criteria.where("_id").is(flightId));
        Update update = new Update().set("active", active);
        Flight updated = mongoTemplate.findAndModify(
                query, update, FindAndModifyOptions.options().returnNew(true), Flight.class);
        return Optional.ofNullable(updated);
    }

    // Only applies an admin edit if every cabin's availableSeats still matches what was loaded.
    public Optional<Flight> updateFlightIfSeatsUnchanged(
            String flightId,
            Flight edited,
            List<Cabin> expectedCabins
    ) {
        List<Criteria> conditions = new ArrayList<>();
        conditions.add(Criteria.where("_id").is(flightId));
        conditions.add(Criteria.where("cabins").size(expectedCabins.size()));
        for (Cabin cabin : expectedCabins) {
            conditions.add(Criteria.where("cabins").elemMatch(
                    Criteria.where("type").is(cabin.getType())
                            .and("availableSeats").is(cabin.getAvailableSeats())
            ));
        }

        Query query = new Query(new Criteria().andOperator(conditions.toArray(new Criteria[0])));
        Update update = new Update()
                .set("flightNumber", edited.getFlightNumber())
                .set("airline", edited.getAirline())
                .set("fromCode", edited.getFromCode())
                .set("fromCity", edited.getFromCity())
                .set("toCode", edited.getToCode())
                .set("toCity", edited.getToCity())
                .set("departureTime", edited.getDepartureTime())
                .set("arrivalTime", edited.getArrivalTime())
                .set("status", edited.getStatus())
                .set("basePrice", edited.getBasePrice())
                .set("cabins", edited.getCabins());

        Flight updated = mongoTemplate.findAndModify(
                query, update, FindAndModifyOptions.options().returnNew(true), Flight.class);
        return Optional.ofNullable(updated);
    }
}

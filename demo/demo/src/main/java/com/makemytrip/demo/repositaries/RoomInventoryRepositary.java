package com.makemytrip.demo.repositaries;

import com.makemytrip.demo.models.RoomNightInventory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Counts booked rooms per hotel, room type, and night using atomic MongoDB updates.
@Repository
public class RoomInventoryRepositary {

    private final MongoTemplate mongoTemplate;

    public RoomInventoryRepositary(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    // Reserves all nights in order. If any night is full, releases every night already taken.
    public boolean tryReserveRoomNights(
            String hotelId,
            String roomKey,
            List<String> nights,
            int roomCount,
            int totalRooms
    ) {
        List<String> reserved = new ArrayList<>();
        try {
            for (String night : nights) {
                if (!tryReserveOneNight(hotelId, roomKey, night, roomCount, totalRooms)) {
                    releaseRoomNights(hotelId, roomKey, reserved, roomCount);
                    return false;
                }
                reserved.add(night);
            }
            return true;
        } catch (DataAccessException ex) {
            // The database failed part-way: give back the nights already taken.
            releaseRoomNights(hotelId, roomKey, reserved, roomCount);
            throw ex;
        }
    }

    public void releaseRoomNights(String hotelId, String roomKey, List<String> nights, int roomCount) {
        for (String night : nights) {
            String id = RoomNightInventory.key(hotelId, roomKey, night);
            Query query = new Query(Criteria.where("_id").is(id).and("bookedRooms").gte(roomCount));
            Update update = new Update().inc("bookedRooms", -roomCount);
            mongoTemplate.updateFirst(query, update, RoomNightInventory.class);
        }
    }

    // Returns the highest bookedRooms across the requested nights for each "hotelId|roomKey".
    public Map<String, Integer> findMaxBookedRooms(Collection<String> hotelIds, List<String> nights) {
        if (hotelIds.isEmpty() || nights.isEmpty()) {
            return Map.of();
        }
        Query query = new Query(Criteria.where("hotelId").in(hotelIds).and("night").in(nights));
        List<RoomNightInventory> rows = mongoTemplate.find(query, RoomNightInventory.class);
        Map<String, Integer> maxByRoom = new HashMap<>();
        for (RoomNightInventory row : rows) {
            String roomId = row.getHotelId() + "|" + row.getRoomKey();
            maxByRoom.merge(roomId, row.getBookedRooms(), Math::max);
        }
        return maxByRoom;
    }

    private boolean tryReserveOneNight(
            String hotelId,
            String roomKey,
            String night,
            int roomCount,
            int totalRooms
    ) {
        if (roomCount > totalRooms) {
            return false;
        }
        String id = RoomNightInventory.key(hotelId, roomKey, night);
        if (tryIncrementExisting(id, hotelId, roomKey, night, roomCount, totalRooms)) {
            return true;
        }
        // First booking ever for this night: create the counter document.
        if (!mongoTemplate.exists(new Query(Criteria.where("_id").is(id)), RoomNightInventory.class)) {
            try {
                mongoTemplate.insert(new RoomNightInventory(id, hotelId, roomKey, night, roomCount, totalRooms));
                return true;
            } catch (DuplicateKeyException ex) {
                // Another user inserted this night at the exact same moment; retry the guarded update.
                return tryIncrementExisting(id, hotelId, roomKey, night, roomCount, totalRooms);
            }
        }
        return false;
    }

    private boolean tryIncrementExisting(
            String id,
            String hotelId,
            String roomKey,
            String night,
            int roomCount,
            int totalRooms
    ) {
        Query query = new Query(Criteria.where("_id").is(id)
                .and("bookedRooms").lte(totalRooms - roomCount));
        Update update = new Update()
                .inc("bookedRooms", roomCount)
                .set("hotelId", hotelId)
                .set("roomKey", roomKey)
                .set("night", night)
                .set("totalRooms", totalRooms);
        RoomNightInventory updated = mongoTemplate.findAndModify(
                query, update, FindAndModifyOptions.options().returnNew(true), RoomNightInventory.class);
        return updated != null;
    }
}

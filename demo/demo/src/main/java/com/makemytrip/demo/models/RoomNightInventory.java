package com.makemytrip.demo.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// One document per hotel, room type, and night (yyyy-MM-dd).
// Its _id is "hotelId|roomKey|night", so two users cannot create the same night twice.
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "RoomNightInventory")
public class RoomNightInventory {
    @Id
    private String id;
    private String hotelId;
    private String roomKey;
    private String night;
    private int bookedRooms;
    private int totalRooms;

    public static String key(String hotelId, String roomKey, String night) {
        return hotelId + "|" + roomKey + "|" + night;
    }
}

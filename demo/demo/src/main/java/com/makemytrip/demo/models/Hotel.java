package com.makemytrip.demo.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "Hotels")
public class Hotel {
    @Id
    private String id;
    private String name;
    private String city;

    // Lowercase copy of the city, so searches ignore capitals and can still use the index.
    private String cityKey;

    private String address;
    private String description;
    private int starRating;
    private List<String> amenities = new ArrayList<>();
    private List<String> images = new ArrayList<>();

    // The cheapest room price, stored so results can be sorted by price.
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal lowestPrice;

    private List<RoomType> roomTypes = new ArrayList<>();
    private boolean active = true;
}

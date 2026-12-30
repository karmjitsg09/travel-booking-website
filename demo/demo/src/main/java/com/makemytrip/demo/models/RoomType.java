package com.makemytrip.demo.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomType {
    private String name;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal pricePerNight;

    private int capacity;
    private int totalRooms;
    private List<String> images;
}

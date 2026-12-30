package com.makemytrip.demo.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

// One cabin class inside a flight, with its own price and seats.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cabin {
    private CabinType type;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal price;

    private int totalSeats;
    private int availableSeats;
}

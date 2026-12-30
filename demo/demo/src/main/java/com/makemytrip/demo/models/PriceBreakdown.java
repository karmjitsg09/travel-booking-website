package com.makemytrip.demo.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceBreakdown {
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal unitPrice;

    // Seats for a flight booking, or rooms for a hotel booking.
    private int quantity;

    // Always 1 for flights.
    private int nights;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal baseAmount;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal taxesAndFees;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal totalAmount;

    private String currency;
}

package com.makemytrip.demo.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "Flights")
public class Flight {
    @Id
    private String id;
    private String flightNumber;
    private String airline;
    private String fromCode;
    private String fromCity;
    private String toCode;
    private String toCity;

    // Instant is always UTC. The website shows it in the traveller's time zone.
    private Instant departureTime;
    private Instant arrivalTime;

    // The cheapest cabin price, stored so results can be sorted by price.
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal basePrice;

    private List<Cabin> cabins = new ArrayList<>();
    private FlightStatus status = FlightStatus.SCHEDULED;
    private boolean active = true;
}

package com.makemytrip.demo.repositaries;

import com.makemytrip.demo.models.Flight;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FlightRepositary extends MongoRepository<Flight, String> {
}

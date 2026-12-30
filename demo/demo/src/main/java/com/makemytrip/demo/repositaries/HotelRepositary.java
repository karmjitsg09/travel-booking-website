package com.makemytrip.demo.repositaries;

import com.makemytrip.demo.models.Hotel;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HotelRepositary extends MongoRepository<Hotel, String> {
}

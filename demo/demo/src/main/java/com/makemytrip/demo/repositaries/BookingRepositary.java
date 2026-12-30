package com.makemytrip.demo.repositaries;

import com.makemytrip.demo.models.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BookingRepositary extends MongoRepository<Booking, String> {
    Optional<Booking> findByIdAndUserId(String id, String userId);

    Page<Booking> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
}

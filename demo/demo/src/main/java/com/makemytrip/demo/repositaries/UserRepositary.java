package com.makemytrip.demo.repositaries;
import com.makemytrip.demo.models.Users;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepositary extends MongoRepository<Users,String>{
    // IgnoreCase so older accounts saved with capital letters can still log in.
    Users findFirstByEmailIgnoreCase(String email);
}

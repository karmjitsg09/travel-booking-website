package com.makemytrip.demo.dto;

import com.makemytrip.demo.models.Users;

public record UserResponse(
        String id,
        String firstname,
        String lastname,
        String email,
        String role,
        String phoneNumber
) {
    public static UserResponse from(Users user) {
        return new UserResponse(
                user.get_id(),
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getRole(),
                user.getPhoneNumber()
        );
    }
}

package com.makemytrip.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TravellerRequest(
        @NotBlank(message = "Traveller first name is required")
        @Size(max = 50, message = "First name must be at most 50 characters")
        String firstName,

        @Size(max = 50, message = "Last name must be at most 50 characters")
        String lastName,

        @NotNull(message = "Traveller age is required")
        @Min(value = 0, message = "Age cannot be negative")
        @Max(value = 120, message = "Age must be at most 120")
        Integer age
) {
}

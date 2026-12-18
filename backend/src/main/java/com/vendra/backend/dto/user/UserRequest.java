package com.vendra.backend.dto.user;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message= "Username is required")
        @Size(min=3, max = 50, message = "Username must be between 3 and 50 characters")
        String username,

        @Size(max = 50, message = "First name must not exceed 50 characters")
        String firstName,

        @Size(max = 50, message = "Last name must not exceed 50 characters")
        String lastName,

        @Size(max = 100, message = "Phone number must not exceed 100 characters")
        String phoneNumber,

        @NotBlank(message= "Email is required")
        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Size(max=100, message= "City must not exceed 100 characters")
        String city,

        @Size(max=100, message= "Country must not exceed 100 characters")
        String country,

        @Size(max=500, message= "Avatar URL must not exceed 500 characters")
        String avatarUrl
) {
}

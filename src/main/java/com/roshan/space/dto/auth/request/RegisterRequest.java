package com.roshan.space.dto.auth.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
        @NotBlank(message = "Username cannot be empty")
        String name,
        @NotBlank(message = "Please enter a valid email")
        @Email(message = "Please enter a valid email")
        @Pattern(
                regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$",
                message = "Email must be valid"
        )
        String email,
        @NotBlank(message = "Password cannot be empty")
        String password) { }

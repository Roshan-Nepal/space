package com.roshan.space.dto.auth.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest (
        @Email(message = "Please enter a valid email")
        @Pattern(
                regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$",
                message = "Email must be valid"
        )
        @NotBlank(message = "Please Enter a Valid Email")
        String email,
        @NotBlank(message = "Password cannot be empty")
        String password){
}

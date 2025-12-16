package com.roshan.space.dto.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @Email(message = "Please enter a valid email")
        String email,
        @NotBlank(message = "New password cannot be empty")
        @Size(min = 8,message = "Password should contain at least 8 digits")
        String newPassword,
        @Pattern(regexp = "\\d{6}",message = "Invalid OTP")
        String otp
) {
}

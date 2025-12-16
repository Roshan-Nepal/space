package com.roshan.space.dto.auth.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Old password cannot be empty")
        String oldPassword,
        @NotBlank(message = "New password cannot be empty")
        @Size(min = 8,message = "Password should contain least 8 digits")
        String newPassword
) { }

package com.roshan.space.dto.auth.request;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
        @NotBlank(message = "Invalid refreshToken")
        String refreshToken
) { }

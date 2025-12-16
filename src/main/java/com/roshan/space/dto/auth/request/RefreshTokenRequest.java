package com.roshan.space.dto.auth.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest (
        @NotBlank(message = "Invalid refresh token")
        String refreshToken) {
}

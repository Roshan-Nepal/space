package com.roshan.space.dto.auth.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SetPasswordRequest(
        @NotBlank(message = "Password cannot be blank")
        @Size(min = 8,message = "Password should contain at least 8 digits")
        String password
) { }

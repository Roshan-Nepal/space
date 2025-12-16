package com.roshan.space.service;

import com.roshan.space.dto.auth.request.*;
import com.roshan.space.dto.auth.response.TokenResponse;
import com.roshan.space.dto.auth.response.UserResponse;
import com.roshan.space.entity.User;

public interface AuthService {
    UserResponse registerUser(RegisterRequest request);
    TokenResponse login(LoginRequest request);

    User loadOrCreateUser(String email, String name);

    void setPassword(User user, SetPasswordRequest request);
    TokenResponse refreshToken(RefreshTokenRequest refreshToken);

    void logout(String token);

    void changePassword(User user,  ChangePasswordRequest request);

    void sendPasswordResetOtp( ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);


}

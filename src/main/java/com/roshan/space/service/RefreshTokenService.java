package com.roshan.space.service;

import com.roshan.space.entity.RefreshToken;
import com.roshan.space.entity.User;

public interface RefreshTokenService {
    RefreshToken create(User user, String token);
//    RefreshToken isValid(String token);
    void revokeByToken(String token);
    void revokeByUser(User user);

    RefreshToken validateAndGet(String refreshedTokenValue);
}

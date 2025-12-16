package com.roshan.space.service;

import com.roshan.space.enums.UserRole;


public interface JwtService {
    String generateAccessToken(String username, UserRole userRole);
    String generateRefreshToken(String username, UserRole userRole);
    String extractUsername(String token);
    boolean validateToken(String token, String username);

}

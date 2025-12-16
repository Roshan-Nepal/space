package com.roshan.space.service.impl;

import com.roshan.space.config.JwtProperties;
import com.roshan.space.entity.RefreshToken;
import com.roshan.space.entity.User;
import com.roshan.space.enums.UserRole;
import com.roshan.space.repository.RefreshTokenRepository;
import com.roshan.space.repository.UserRepository;
import com.roshan.space.service.AuthService;
import com.roshan.space.service.JwtService;
import com.roshan.space.service.RefreshTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {


    private final JwtProperties jwtProperties;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private String generateToken(String username, long expirationTime, UserRole userRole) {
        Map<String, Object> claims = new HashMap<String, Object>();
        claims.put("roles", userRole.name());
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSigningKey())
                .compact();
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(jwtProperties.getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public String generateAccessToken(String username, UserRole userRole) {
        return generateToken(username, jwtProperties.getAccessTokenExpireTime(), userRole);
    }

    @Override
    public String generateRefreshToken(String email, UserRole userRole) {
        String token = generateToken(email, jwtProperties.getRefreshTokenExpireTime(), userRole);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));
        RefreshToken refreshTokenEntity = refreshTokenService.create(user, token);
        return refreshTokenEntity.getRefreshToken();
    }

    @Override
    public String extractUsername(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    private <T> T extractClaims(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Override
    public boolean validateToken(String token, String username) {
        final String extractUsername = extractUsername(token);
        return (username.equals(extractUsername) && !isTokenExpired(token));
    }


    private boolean isTokenExpired(String token) {
        return extractClaims(token, Claims::getExpiration).before(new Date());
    }
}

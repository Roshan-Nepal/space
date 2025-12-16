package com.roshan.space.service.impl;

import com.roshan.space.config.JwtProperties;
import com.roshan.space.entity.RefreshToken;
import com.roshan.space.entity.User;
import com.roshan.space.repository.RefreshTokenRepository;
import com.roshan.space.service.RefreshTokenService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Transactional
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    @Override
    public RefreshToken create(User user, String token) {
        Instant now = Instant.now();
        RefreshToken refreshToken = RefreshToken
                .builder()
                .user(user)
                .refreshToken(token)
                .createTime(now)
                .expireTime(now.plusMillis(jwtProperties.getRefreshTokenExpireTime()))
        .build();
        return refreshTokenRepository.save(refreshToken);
    }

//    @Override
//    public RefreshToken isValid(String token) {
//        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByRefreshToken(token);
//        return refreshToken.map(value -> value.getExpireTime().isAfter(Instant.now())).orElse(false);
//    }


    @Transactional
    @Override
    public void revokeByToken(String token) {
        refreshTokenRepository.deleteByRefreshToken(token);
    }

    @Transactional
    @Override
    public void revokeByUser(User user) {
        refreshTokenRepository.deleteByUser(user);

    }

    @Transactional
    @Override
    public RefreshToken validateAndGet(String refreshedTokenValue) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByRefreshToken(refreshedTokenValue)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        if(refreshToken.getExpireTime().isBefore(Instant.now())) {
            throw new BadCredentialsException("Invalid refresh token");
        }
        return refreshToken;
    }
}

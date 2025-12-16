package com.roshan.space.service.impl;

import com.roshan.space.dto.auth.request.*;
import com.roshan.space.dto.auth.response.TokenResponse;
import com.roshan.space.dto.auth.response.UserResponse;
import com.roshan.space.entity.RefreshToken;
import com.roshan.space.entity.User;
import com.roshan.space.enums.AuthProvider;
import com.roshan.space.enums.UserRole;
import com.roshan.space.mapper.UserMapper;
import com.roshan.space.repository.UserRepository;
import com.roshan.space.service.AuthService;
import com.roshan.space.service.JwtService;
import com.roshan.space.service.OtpService;
import com.roshan.space.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final OtpService otpService;



    @Transactional
    @Override
    public UserResponse registerUser(RegisterRequest request) {
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .userRole(UserRole.USER)
                .password(passwordEncoder
                        .encode(request.password()))
                .authProvider(AuthProvider.LOCAL)
                .build();
        if(userRepository.findByEmail(request.email()).isPresent()) {
            throw new BadCredentialsException("Email already in use");
        }
        User savedUser = userRepository.save(user);
        System.out.println("hello  " + savedUser);
        return UserMapper.toResponse(savedUser);
    }


    @Transactional
    @Override
    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        if(authentication.isAuthenticated()) {
            User user = (User) authentication.getPrincipal();
            UserRole userRole = user.getUserRole();
            String accessToken = jwtService.generateAccessToken(user.getEmail(),userRole);
            String refreshToken = jwtService.generateRefreshToken(user.getEmail(),userRole);
            return new TokenResponse(accessToken, refreshToken);
        }
        throw new BadCredentialsException("Invalid credentials");

    }


    @Override
    public User loadOrCreateUser(String email, String name) {
        Optional<User> user = userRepository.findByEmailandName(email,name);
        if(user.isPresent()){
            System.out.println("user found" + "Email " + user.get().getEmail() + " name " + user.get().getName() + "Role : " + user.get().getUserRole() + "AUthProvider: " + user.get().getAuthProvider());
            return user.get();
        }
        System.out.println("user not found");
        User user1 = User.builder()
                .email(email)
                .authProvider(AuthProvider.GOOGLE)
                .name(name)
                .password(null)
                .userRole(UserRole.USER)
                .build();
        return userRepository.save(user1);
    }

    @Transactional
    @Override
    public void setPassword(User user, SetPasswordRequest request) {

        User dbUser = userRepository.findById(user.getId())
                .orElseThrow(() ->  new UsernameNotFoundException("User not found"));
        if(dbUser.getAuthProvider() !=AuthProvider.GOOGLE || dbUser.getPassword() != null) {
            throw new IllegalStateException("Password already set");
        }


        dbUser.setPassword(passwordEncoder.encode(request.password()));

    }

    @Transactional
    @Override
    public TokenResponse refreshToken(RefreshTokenRequest refreshToken) {
        String refreshedTokenValue = refreshToken.refreshToken();
        RefreshToken returnedRefreshToken = refreshTokenService.validateAndGet(refreshedTokenValue);
        User user = returnedRefreshToken.getUser();
        String newAccessToken = jwtService.generateAccessToken(user.getEmail(),user.getUserRole());
        return new TokenResponse(newAccessToken, returnedRefreshToken.getRefreshToken());
    }

    @Transactional
    @Override
    public void logout(String token) {
        refreshTokenService.revokeByToken(token);
    }

    @Transactional
    @Override
    public void changePassword(User user, ChangePasswordRequest request) {
        User dbUser = userRepository.findById(user.getId()).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if(!passwordEncoder.matches(request.oldPassword(), dbUser.getPassword())) {
            throw new BadCredentialsException("Your current password is incorrect");
        }
        if(passwordEncoder.matches(request.newPassword(), dbUser.getPassword())) {
            throw new BadCredentialsException("New password must be different from the old password");
        }
        dbUser.setPassword(passwordEncoder.encode(request.newPassword()));
        refreshTokenService.revokeByUser(dbUser);
    }

    @Override
    @Transactional
    public void sendPasswordResetOtp(ForgotPasswordRequest request) {
        String email = request.email();
        userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        otpService.createAndSendPasswordResetOtp(email);
    }

    @Transactional
    @Override
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.email()).orElseThrow(() -> new RuntimeException("User not found"));
        otpService.validateOtp(user.getEmail(), request.otp());
        user.setPassword(passwordEncoder.encode(request.newPassword()));
    }


}

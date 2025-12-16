package com.roshan.space.service.impl;

import com.roshan.space.entity.PasswordResetOtp;
import com.roshan.space.repository.PasswordResetOtpRepository;
import com.roshan.space.service.EmailService;
import com.roshan.space.service.OtpService;
import com.roshan.space.utils.OtpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {
    private final PasswordResetOtpRepository passwordResetOtpRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public void createAndSendPasswordResetOtp(String email) {

        passwordResetOtpRepository.deleteByEmail(email);
        String otp = OtpUtil.generateOtp();
        PasswordResetOtp resetOtp = PasswordResetOtp.builder().email(email)
                .otp(otp)
                .expiresAt(Instant.now().plusSeconds(300)).build();
        emailService.sendPasswordResetOtp(passwordResetOtpRepository.save(resetOtp));
    }

    @Override
    public void validateOtp(String email, String otp) {
        PasswordResetOtp otpEntity = passwordResetOtpRepository.getByEmailAndOtp(email, otp).orElseThrow(() -> new BadCredentialsException("Invalid OTP"));

        if (otpEntity.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("OTP is expired");
        }
        passwordResetOtpRepository.deleteByEmail(email);
    }
}

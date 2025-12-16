package com.roshan.space.repository;

import com.roshan.space.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {
    Optional<PasswordResetOtpRepository> findByEmailAndOtp(String email, String otp);
    void deleteByEmail(String email);

    Optional<PasswordResetOtp> getByOtp(String otp);

    Optional<PasswordResetOtp> getByEmailAndOtp(String email, String otp);
}

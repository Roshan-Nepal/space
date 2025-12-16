package com.roshan.space.service;

public interface OtpService {
    void createAndSendPasswordResetOtp(String email);
    void validateOtp(String email,String otp);
}

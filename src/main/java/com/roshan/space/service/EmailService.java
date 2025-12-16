package com.roshan.space.service;

import com.roshan.space.entity.PasswordResetOtp;

public interface EmailService{
    void sendPasswordResetOtp(PasswordResetOtp otp);
}

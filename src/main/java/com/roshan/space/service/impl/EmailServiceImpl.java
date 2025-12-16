package com.roshan.space.service.impl;

import com.roshan.space.entity.PasswordResetOtp;
import com.roshan.space.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;

    @Override
    public void sendPasswordResetOtp(PasswordResetOtp otp) {

        String sender;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(otp.getEmail());
        message.setSubject("Password Reset OTP");
        message.setText("Your OTP is: " + otp.getOtp() + "\nValid for 5 minutes.");
        message.setFrom("vidyabstr@gmail.com");
        mailSender.send(message);
    }
}

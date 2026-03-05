package com.example.Ecommerce_DemoProject.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendActivationEmail(String toEmail, String token) {

        String activationLink =
                "http://localhost:8080/api/customer/activate?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("Activate your account");

        message.setText(
                "Welcome to our platform!\n\n"
                        + "Please click the link below to activate your account:\n"
                        + activationLink
        );

        mailSender.send(message);
    }
}

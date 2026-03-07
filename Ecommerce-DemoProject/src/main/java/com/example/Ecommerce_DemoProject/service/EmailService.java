package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.exception.EmailSendException;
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

    @Async
    public void sendSellerRegistrationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(email);
            message.setSubject("Seller Registration Successful");
            message.setText(
                    "Hello,\n\n" +
                            "Your seller account has been successfully registered.\n" +
                            "It is currently pending admin approval.\n\n" +
                            "You will receive another email once the account is approved.\n\n" +
                            "Regards,\n" +
                            "Ecommerce Team"
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("Failed to send seller registration email");
        }
    }
}

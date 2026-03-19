package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.exception.EmailSendException;
import com.example.Ecommerce_DemoProject.service.EmailService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    @Async
    public void sendActivationEmail(String toEmail, String token) {

        String activationLink =
                "http://localhost:8080/customer/activate?token=" + token;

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

    @Override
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

    @Override
    @Async
    public void sendForgotPasswordEmail(String toEmail, String token) {

        try {

            String resetLink =
                    "http://localhost:8080/auth/reset-password?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(toEmail);
            message.setSubject("Reset Your Password");

            message.setText(
                    "Hello,\n\n" +
                            "We received a request to reset your password.\n\n" +
                            "Please click the link below to reset your password:\n" +
                            resetLink + "\n\n" +
                            "This link will expire in 15 minutes.\n\n" +
                            "If you did not request a password reset, please ignore this email.\n\n" +
                            "Regards,\n" +
                            "Ecommerce Team"
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("Failed to send forgot password email");
        }
    }

    @Override
    @Async
    public void sendPasswordResetSuccessEmail(String email){

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(email);
            message.setSubject("Password Updated Successfully");

            message.setText(
                    "Hello,\n\n" +
                            "Your password has been successfully updated.\n\n" +
                            "If you did not perform this action, please contact support immediately.\n\n" +
                            "Regards,\n" +
                            "Ecommerce Team"
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("Failed to send password reset confirmation email");
        }
    }

    @Override
    @Async
    public void sendCustomerActivationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(email);
            message.setSubject("Account Activated Successfully");

            message.setText(
                    "Hello,\n\n" +
                            "Your account has been successfully activated by the administrator.\n\n" +
                            "You can now login to the platform.\n\n" +
                            "Regards,\n" +
                            "Ecommerce Team"
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("Failed to send customer activation confirmation email");
        }
    }

    @Override
    @Async
    public void sendCustomerDeactivationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(email);
            message.setSubject("Account Deactivated");

            message.setText(
                    "Hello,\n\n" +
                            "Your account has been deactivated by the administrator.\n\n" +
                            "If you believe this action was taken in error, please contact support.\n\n" +
                            "Regards,\n" +
                            "Ecommerce Team"
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("Failed to send customer deactivation email");
        }
    }

    @Override
    @Async
    public void sendSellerActivationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(email);
            message.setSubject("Seller Account Activated Successfully");

            message.setText(
                    "Hello,\n\n" +
                            "Your seller account has been successfully activated by the administrator.\n\n" +
                            "You can now login and start listing your products on the platform.\n\n" +
                            "Regards,\n" +
                            "Ecommerce Team"
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("Failed to send seller activation confirmation email");
        }
    }

    @Override
    @Async
    public void sendSellerDeactivationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(email);
            message.setSubject("Seller Account Deactivated");

            message.setText(
                    "Hello,\n\n" +
                            "Your seller account has been deactivated by the administrator.\n\n" +
                            "If you believe this was done by mistake, please contact support.\n\n" +
                            "Regards,\n" +
                            "Ecommerce Team"
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("Failed to send seller deactivation email");
        }
    }

    @Override
    @Async
    public void sendPasswordUpdateEmail(String email) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("Password Updated Successfully");

        message.setText(
                "Hello,\n\n" +
                        "Your password has been successfully updated.\n\n" +
                        "If you did not perform this action please contact support.\n\n" +
                        "Regards,\nTeam"
        );

        mailSender.send(message);
    }

    @Override
    @Async
    public void sendProductCreationEmailToAdmin(String productName, String sellerEmail) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo("dhawalsrivastava2583@gmail.com");
        message.setSubject("New Product Created");

        message.setText(
                "Hello Admin,\n\n" +
                        "A new product has been created.\n\n" +
                        "Product Name: " + productName + "\n" +
                        "Seller: " + sellerEmail + "\n\n" +
                        "Please review and activate the product.\n\n" +
                        "Regards,\nTeam"
        );

        mailSender.send(message);
    }

    @Override
    @Async
    public void sendProductActivatedEmail(String email, String productName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Product Activated");
            message.setText(
                    "Hello,\n\n" +
                            "Your product '" + productName + "' has been activated by admin.\n\n" +
                            "Regards,\nEcommerce Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            throw new EmailSendException("Failed to send product activation email");
        }
    }

    @Override
    @Async
    public void sendProductDeactivatedEmail(String email, String productName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Product Deactivated");
            message.setText(
                    "Hello,\n\n" +
                            "Your product '" + productName + "' has been deactivated by admin.\n\n" +
                            "Regards,\nEcommerce Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            throw new EmailSendException("Failed to send product deactivation email");
        }
    }

}

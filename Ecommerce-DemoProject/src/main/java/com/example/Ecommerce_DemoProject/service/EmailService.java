package com.example.Ecommerce_DemoProject.service;

public interface EmailService {

    void sendActivationEmail(String toEmail, String token);

    void sendSellerRegistrationEmail(String email);

    void sendForgotPasswordEmail(String toEmail, String token);

    void sendPasswordResetSuccessEmail(String email);

    void sendCustomerActivationEmail(String email);

    void sendCustomerDeactivationEmail(String email);

    void sendSellerActivationEmail(String email);

    void sendSellerDeactivationEmail(String email);

    void sendPasswordUpdateEmail(String email);

    void sendProductCreationEmailToAdmin(String productName, String sellerEmail);

    void sendProductActivatedEmail(String email, String productName);

    void sendProductDeactivatedEmail(String email, String productName);
}

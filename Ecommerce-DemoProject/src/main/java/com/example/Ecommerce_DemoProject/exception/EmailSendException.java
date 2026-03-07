package com.example.Ecommerce_DemoProject.exception;

public class EmailSendException extends BusinessException {
    public EmailSendException(String email) {
        super("Failed to send seller registration email" + email);
    }
}

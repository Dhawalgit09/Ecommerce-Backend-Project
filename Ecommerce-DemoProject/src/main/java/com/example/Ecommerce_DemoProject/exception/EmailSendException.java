package com.example.Ecommerce_DemoProject.exception;

public class EmailSendException extends BusinessException {
    public EmailSendException(String email) {
        super("exception.email.send.failed", email);
    }
}

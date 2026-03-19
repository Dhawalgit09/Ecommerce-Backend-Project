package com.example.Ecommerce_DemoProject.exception;

public class EmailAlreadyExistsException extends BusinessException {

    public EmailAlreadyExistsException(String email) {
        super("exception.email.alreadyExists", email);
    }
}

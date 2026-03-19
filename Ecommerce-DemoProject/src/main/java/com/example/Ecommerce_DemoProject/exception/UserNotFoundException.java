package com.example.Ecommerce_DemoProject.exception;

public class UserNotFoundException extends BusinessException{

    public UserNotFoundException(String email) {
        super("exception.user.notFound", email);
    }
}

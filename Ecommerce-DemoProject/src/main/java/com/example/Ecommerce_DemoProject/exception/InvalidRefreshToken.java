package com.example.Ecommerce_DemoProject.exception;

public class InvalidRefreshToken extends BusinessException{
    public InvalidRefreshToken(String message) {
        super(message);
    }
}

package com.example.Ecommerce_DemoProject.exception;

public class InvalidActivationTokenException extends BusinessException {

    public InvalidActivationTokenException() {
        super("Invalid activation token");
    }

}

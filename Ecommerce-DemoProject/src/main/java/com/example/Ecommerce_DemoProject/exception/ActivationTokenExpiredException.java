package com.example.Ecommerce_DemoProject.exception;

public class ActivationTokenExpiredException extends BusinessException {

    public ActivationTokenExpiredException() {
        super("exception.activation.token.expired");
    }
}

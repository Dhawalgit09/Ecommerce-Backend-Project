package com.example.Ecommerce_DemoProject.exception;

public class ActivationTokenExpiredException extends BusinessException {

    public ActivationTokenExpiredException() {

        super("Activation token expired. New activation link sent.");
    }
}

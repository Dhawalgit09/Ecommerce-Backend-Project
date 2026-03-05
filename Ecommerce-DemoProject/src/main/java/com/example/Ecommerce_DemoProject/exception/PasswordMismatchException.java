package com.example.Ecommerce_DemoProject.exception;

public class PasswordMismatchException extends BusinessException {

    public PasswordMismatchException() {
        super("Password and confirm password do not match");
    }
}
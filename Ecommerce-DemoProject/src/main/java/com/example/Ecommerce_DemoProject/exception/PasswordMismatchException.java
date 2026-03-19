package com.example.Ecommerce_DemoProject.exception;

public class PasswordMismatchException extends BusinessException {

    public PasswordMismatchException() {
        super("exception.password.mismatch");
    }
}

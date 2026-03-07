package com.example.Ecommerce_DemoProject.exception;

public class AccountLockedException extends BusinessException{
    public AccountLockedException(String message) {
        super(message);
    }
}

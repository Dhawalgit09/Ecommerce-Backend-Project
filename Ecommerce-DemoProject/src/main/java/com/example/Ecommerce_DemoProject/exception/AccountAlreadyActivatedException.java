package com.example.Ecommerce_DemoProject.exception;

public class AccountAlreadyActivatedException extends BusinessException{

    public AccountAlreadyActivatedException() {
        super("Account is already activated");
    }
}

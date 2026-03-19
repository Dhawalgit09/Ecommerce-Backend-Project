package com.example.Ecommerce_DemoProject.exception;

public class AccountAlreadyActivatedException extends BusinessException{

    public AccountAlreadyActivatedException() {
        super("exception.account.alreadyActivated");
    }
}

package com.example.Ecommerce_DemoProject.exception;

import javax.naming.AuthenticationException;

public class TokenAlreadyLoggedOutException extends BusinessException{

    public TokenAlreadyLoggedOutException(String message) {
        super(message);
    }
}

package com.example.Ecommerce_DemoProject.exception;

public class InvalidRequestException extends BusinessException{
    public InvalidRequestException(String message){
        super(message);
    }
}

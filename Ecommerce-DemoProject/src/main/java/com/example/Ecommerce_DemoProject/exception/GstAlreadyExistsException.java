package com.example.Ecommerce_DemoProject.exception;

public class GstAlreadyExistsException extends BusinessException {

    public GstAlreadyExistsException(String gst) {
        super("exception.gst.alreadyExists", gst);
    }
}

package com.example.Ecommerce_DemoProject.exception;

public class GstAlreadyExistsException extends BusinessException {

    public GstAlreadyExistsException(String gst) {
        super("GST already exists: " + gst);
    }
}

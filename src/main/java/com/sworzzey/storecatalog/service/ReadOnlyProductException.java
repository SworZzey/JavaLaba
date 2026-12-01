package com.sworzzey.storecatalog.service;

public class ReadOnlyProductException extends RuntimeException {
    public ReadOnlyProductException(String message) {
        super(message);
    }

}

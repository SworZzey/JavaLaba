package com.sworzzey.storecatalog.service;

public class InvalidCatalogFileException extends RuntimeException {
    public InvalidCatalogFileException(String message, Throwable cause) {
        super(message, cause);
    }
}

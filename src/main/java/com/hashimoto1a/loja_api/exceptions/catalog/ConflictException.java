package com.hashimoto1a.loja_api.exceptions.catalog;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}

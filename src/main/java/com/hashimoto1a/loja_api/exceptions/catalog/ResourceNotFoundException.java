package com.hashimoto1a.loja_api.exceptions.catalog;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}

package com.hashimoto1a.loja_api.exceptions.orders;

import com.hashimoto1a.loja_api.exceptions.catalog.ConflictException;

public class InsufficientStockException extends ConflictException {
    public InsufficientStockException(String productName) {
        super("Insufficient Stock for the product" + productName);
    }
}

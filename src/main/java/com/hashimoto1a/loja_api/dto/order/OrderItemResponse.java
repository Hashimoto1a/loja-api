package com.hashimoto1a.loja_api.dto.order;

import com.hashimoto1a.loja_api.model.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(Long productId, String ProductName, int quantity,
                                BigDecimal unitPrice, BigDecimal subtotal) {

    public static OrderItemResponse from(OrderItem item){
        return new OrderItemResponse(item.getProduct().getId(), item.getProduct().getName(),
                item.getQuantity(), item.getUnitPrice(), item.subtotal());
    }

}

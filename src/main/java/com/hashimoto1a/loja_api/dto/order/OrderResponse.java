package com.hashimoto1a.loja_api.dto.order;

import com.hashimoto1a.loja_api.enums.OrderStatus;
import com.hashimoto1a.loja_api.model.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(UUID id, OrderStatus status, BigDecimal totalAmount,
                            LocalDateTime createdAt, List<OrderItemResponse> items) {

    public static OrderResponse from(Order order){
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotalAmount(),
                order.getCreatedAt(), order.getItems().stream().map(OrderItemResponse::from).toList());
    }
}

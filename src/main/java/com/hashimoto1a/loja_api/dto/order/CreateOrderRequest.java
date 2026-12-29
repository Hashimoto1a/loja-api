package com.hashimoto1a.loja_api.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(@NotEmpty @Valid List<OrderItemRequest> items) {
}

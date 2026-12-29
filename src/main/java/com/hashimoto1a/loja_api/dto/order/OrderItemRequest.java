package com.hashimoto1a.loja_api.dto.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemRequest(@NotNull long productId, @Positive int quantity) {
}

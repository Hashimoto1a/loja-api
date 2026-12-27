package com.hashimoto1a.loja_api.dto.catalog;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(@NotNull Long categoryId, @NotBlank @Size(max = 150) String name,
                             @Size(max = 1000) String description,
                             @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction =2)BigDecimal price,
                            @PositiveOrZero int stockQuantity) {
}

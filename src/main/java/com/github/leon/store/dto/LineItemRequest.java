package com.github.leon.store.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class LineItemRequest {
    @NotNull
    private Long itemId;

    @NotNull
    @Positive
    private Long quantity;
}

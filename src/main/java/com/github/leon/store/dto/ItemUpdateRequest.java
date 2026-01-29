package com.github.leon.store.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class ItemUpdateRequest {
    @NotEmpty
    private String name;

    @NotNull
    @Digits(integer = 6, fraction = 2)
    private BigDecimal unitPrice;

    @NotNull
    private Long version;
}

package com.github.leon.store.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class PurchaseRequest {
    @NotEmpty
    @Valid
    private List<LineItemRequest> lineItems;

    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal discount;
}

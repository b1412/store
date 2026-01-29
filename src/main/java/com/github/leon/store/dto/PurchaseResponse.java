package com.github.leon.store.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class PurchaseResponse {
    private Long id;
    private List<LineItemResponse> lineItems;
    private BigDecimal totalCost;
    private BigDecimal discount;
}

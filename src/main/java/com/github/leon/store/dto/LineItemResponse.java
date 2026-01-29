package com.github.leon.store.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class LineItemResponse {
    private Long itemId;
    private String itemName;
    private BigDecimal unitPrice;
    private Long quantity;
    private BigDecimal subTotal;
    private BigDecimal discount;
}

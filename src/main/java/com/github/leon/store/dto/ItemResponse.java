package com.github.leon.store.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ItemResponse {
    private Long id;
    private String name;
    private BigDecimal unitPrice;
    private Long version;
}

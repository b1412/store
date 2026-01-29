package com.github.leon.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
public class LineItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    @NotNull
    private Long itemId;

    @Column
    private String itemName;

    @Column
    private BigDecimal unitPrice;

    @Column
    @NotNull
    private Long quantity;

    @Column
    private BigDecimal subTotal;

    @Column
    private BigDecimal discount;
}

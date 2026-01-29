package com.github.leon.store.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
@Entity
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany
    @NotEmpty
    private List<LineItem> lineItems;

    @Column
    private BigDecimal totalCost;

    @DecimalMin(value = "0.0", inclusive = false)
    @Column
    private BigDecimal discount;
}

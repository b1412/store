package com.github.leon.store.mapper;

import com.github.leon.store.dto.PurchaseRequest;
import com.github.leon.store.dto.PurchaseResponse;
import com.github.leon.store.entity.Purchase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = LineItemMapper.class)
public interface PurchaseMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "totalCost", ignore = true)
    Purchase toEntity(PurchaseRequest request);

    PurchaseResponse toResponse(Purchase purchase);
}

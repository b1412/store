package com.github.leon.store.mapper;

import com.github.leon.store.dto.LineItemRequest;
import com.github.leon.store.dto.LineItemResponse;
import com.github.leon.store.entity.LineItem;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LineItemMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "itemName", ignore = true)
    @Mapping(target = "unitPrice", ignore = true)
    @Mapping(target = "subTotal", ignore = true)
    @Mapping(target = "discount", ignore = true)
    LineItem toEntity(LineItemRequest request);

    LineItemResponse toResponse(LineItem lineItem);

    List<LineItemResponse> toResponses(List<LineItem> lineItems);
}

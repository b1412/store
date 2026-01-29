package com.github.leon.store.mapper;

import com.github.leon.store.dto.ItemRequest;
import com.github.leon.store.dto.ItemResponse;
import com.github.leon.store.dto.ItemUpdateRequest;
import com.github.leon.store.entity.Item;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ItemMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    Item toEntity(ItemRequest request);

    ItemResponse toResponse(Item item);

    List<ItemResponse> toResponses(List<Item> items);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(ItemUpdateRequest request, @MappingTarget Item item);
}

package com.github.leon.store.service;

import com.github.leon.store.dto.ItemRequest;
import com.github.leon.store.dto.ItemResponse;
import com.github.leon.store.dto.ItemUpdateRequest;
import com.github.leon.store.entity.Item;
import com.github.leon.store.mapper.ItemMapper;
import com.github.leon.store.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.List;

@Service
public class ItemService {
    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    public ItemService(ItemRepository itemRepository, ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
    }

    public List<ItemResponse> findItems() {
        List<Item> items = itemRepository.findAll();
        return itemMapper.toResponses(items);
    }

    @Transactional
    public ItemResponse saveItem(ItemRequest request) {
        Item item = itemMapper.toEntity(request);
        itemRepository.save(item);
        return itemMapper.toResponse(item);
    }

    @Transactional
    public ItemResponse updateItem(Long id, ItemUpdateRequest request) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("item not found, id is " + id));
        if (!request.getVersion().equals(item.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(Item.class, id);
        }
        itemMapper.updateEntity(request, item);
        itemRepository.save(item);
        return itemMapper.toResponse(item);
    }
}

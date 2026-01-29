package com.github.leon.store.controller;

import com.github.leon.store.dto.ItemRequest;
import com.github.leon.store.dto.ItemResponse;
import com.github.leon.store.dto.ItemUpdateRequest;
import com.github.leon.store.service.ItemService;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public ResponseEntity<List<ItemResponse>> getItems() {
        return ResponseEntity.ok(itemService.findItems());
    }


    @PostMapping
    public ResponseEntity<?> createItem(@RequestBody @Valid ItemRequest item) {
        return ResponseEntity.ok(itemService.saveItem(item));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateItem(@PathVariable Long id, @RequestBody @Valid ItemUpdateRequest item) {
        return ResponseEntity.ok(itemService.updateItem(id, item));
    }

}

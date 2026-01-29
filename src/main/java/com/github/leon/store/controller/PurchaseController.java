package com.github.leon.store.controller;

import com.github.leon.store.dto.PurchaseRequest;
import com.github.leon.store.dto.PurchaseResponse;
import com.github.leon.store.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/purchases")
public class PurchaseController {
    private final PurchaseService purchaseService;

    @Autowired
    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }


    @PostMapping
    public ResponseEntity<?> createPurchase(@Valid @RequestBody PurchaseRequest purchase) {
        PurchaseResponse response = purchaseService.savePurchase(purchase);
        return ResponseEntity.ok(response);
    }
}

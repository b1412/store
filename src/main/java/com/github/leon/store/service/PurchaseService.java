package com.github.leon.store.service;

import com.github.leon.store.entity.LineItem;
import com.github.leon.store.dto.PurchaseRequest;
import com.github.leon.store.dto.PurchaseResponse;
import com.github.leon.store.entity.Purchase;
import com.github.leon.store.mapper.PurchaseMapper;
import com.github.leon.store.repository.ItemRepository;
import com.github.leon.store.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static java.math.RoundingMode.HALF_UP;

@Service
public class PurchaseService {
    private static final Integer SCALE = 2;
    private final PurchaseRepository purchaseRepository;
    private final ItemRepository itemRepository;
    private final PurchaseMapper purchaseMapper;

    public PurchaseService(PurchaseRepository purchaseRepository, ItemRepository itemRepository, PurchaseMapper purchaseMapper) {
        this.purchaseRepository = purchaseRepository;
        this.itemRepository = itemRepository;
        this.purchaseMapper = purchaseMapper;
    }

    @Transactional
    public PurchaseResponse savePurchase(PurchaseRequest request) {
        Purchase purchase = purchaseMapper.toEntity(request);
        List<LineItem> lineItems = purchase.getLineItems();
        BigDecimal totalCost = BigDecimal.ZERO;

        for (LineItem lineItem : lineItems) {
            var itemOption = itemRepository.findById(lineItem.getItemId());
            if (itemOption.isEmpty()) {
                throw new IllegalArgumentException("item not found, id is " + lineItem.getItemId());
            }
            var item = itemOption.get();
            lineItem.setItemName(item.getName());
            lineItem.setUnitPrice(item.getUnitPrice());
            var subTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(lineItem.getQuantity()));
            lineItem.setSubTotal(subTotal);
            totalCost = totalCost.add(subTotal);
        }

        BigDecimal discount = purchase.getDiscount();
        if (discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            if (totalCost.compareTo(discount) < 0) {
                throw new IllegalArgumentException("Discount cannot be greater than total cost");
            }
            distributeDiscount(lineItems, discount, totalCost);
            totalCost = totalCost.subtract(discount);
        }

        purchase.setTotalCost(totalCost);
        purchaseRepository.save(purchase);
        return purchaseMapper.toResponse(purchase);
    }

    private void distributeDiscount(List<LineItem> lineItems, BigDecimal totalDiscount, BigDecimal totalCost) {
        BigDecimal remainingDiscount = totalDiscount;
        BigDecimal distributedDiscount = BigDecimal.ZERO;

        for (int i = 0; i < lineItems.size(); i++) {
            LineItem lineItem = lineItems.get(i);
            BigDecimal itemDiscount = totalDiscount.multiply(lineItem.getSubTotal().divide(totalCost, SCALE + 1, HALF_UP)).setScale(SCALE, HALF_UP);

            if (i == lineItems.size() - 1) {
                itemDiscount = remainingDiscount.subtract(distributedDiscount);
            }

            lineItem.setDiscount(itemDiscount);
            lineItem.setSubTotal(lineItem.getSubTotal().subtract(itemDiscount));
            distributedDiscount = distributedDiscount.add(itemDiscount);
        }
    }
}

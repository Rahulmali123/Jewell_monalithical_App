package com.jewell.service;

import org.springframework.data.domain.Page;

import com.jewell.dto.InventoryDto;

public interface InventoryService {

    InventoryDto createInventory(InventoryDto inventoryDto);

    InventoryDto updateInventory(Long id, InventoryDto inventoryDto);

    InventoryDto getInventoryById(Long id);

    Page<InventoryDto> getAllInventory(int page, int size);

    void deleteInventory(Long id);
}
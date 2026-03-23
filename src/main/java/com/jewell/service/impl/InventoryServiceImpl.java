package com.jewell.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.jewell.dto.InventoryDto;
import com.jewell.entity.Inventory;
import com.jewell.entity.Product;
import com.jewell.repo.InventoryRepository;
import com.jewell.repo.ProductRepository;
import com.jewell.service.InventoryService;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public InventoryDto createInventory(InventoryDto inventoryDto) {
        Inventory inventory = new Inventory();
        Product product = productRepository.findById(inventoryDto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        inventory.setProduct(product);
        inventory.setQuantity(inventoryDto.getQuantity());
        Inventory saved = inventoryRepository.save(inventory);
        return modelMapper.map(saved, InventoryDto.class);
    }

    @Override
    public InventoryDto updateInventory(Long id, InventoryDto inventoryDto) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));
        Product product = productRepository.findById(inventoryDto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        inventory.setProduct(product);
        inventory.setQuantity(inventoryDto.getQuantity());
        Inventory updated = inventoryRepository.save(inventory);
        return modelMapper.map(updated, InventoryDto.class);
    }

    @Override
    public InventoryDto getInventoryById(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));
        return modelMapper.map(inventory, InventoryDto.class);
    }

    @Override
    public Page<InventoryDto> getAllInventory(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Inventory> inventoryPage = inventoryRepository.findAll(pageable);
        return inventoryPage.map(i -> modelMapper.map(i, InventoryDto.class));
    }

    @Override
    public void deleteInventory(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));
        inventoryRepository.delete(inventory);
    }
}
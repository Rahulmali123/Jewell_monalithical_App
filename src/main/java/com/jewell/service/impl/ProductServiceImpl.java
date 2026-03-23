package com.jewell.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jewell.dto.ProductDto;
import com.jewell.entity.Product;
import com.jewell.repo.ProductRepository;
import com.jewell.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    // Create product safely
    @Override
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        Product product = modelMapper.map(productDto, Product.class);

        // Ensure ID is null for new product
        product.setId(null);

        Product saved = productRepository.save(product);
        return modelMapper.map(saved, ProductDto.class);
    }

    // Update product safely
    @Override
    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(productDto.getName());
        product.setCategory(productDto.getCategory());
        product.setPrice(productDto.getPrice());
        product.setWeight(productDto.getWeight());
        product.setMaterial(productDto.getMaterial());

        Product updated = productRepository.save(product);
        return modelMapper.map(updated, ProductDto.class);
    }

    // Get product by ID
    @Override
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return modelMapper.map(product, ProductDto.class);
    }

    // Get all products with pagination
    @Override
    public Page<ProductDto> getAllProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Product> products = productRepository.findAll(pageable);
        return products.map(p -> modelMapper.map(p, ProductDto.class));
    }

    // Delete product safely
    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        productRepository.delete(product);
    }

    // Optional: Combined create or update method
    @Override
    @Transactional
    public ProductDto saveOrUpdateProduct(ProductDto productDto) {
        Product product;
        if (productDto.getId() != null) {
            // Update existing
            product = productRepository.findById(productDto.getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            product.setName(productDto.getName());
            product.setCategory(productDto.getCategory());
            product.setPrice(productDto.getPrice());
            product.setWeight(productDto.getWeight());
            product.setMaterial(productDto.getMaterial());
        } else {
            // New product
            product = modelMapper.map(productDto, Product.class);
        }

        Product saved = productRepository.save(product);
        return modelMapper.map(saved, ProductDto.class);
    }
}
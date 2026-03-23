package com.jewell.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto
{
    private Long id;
    private String name;
    private String category;
    private Double price;
    private Double weight;
    private String material;
}
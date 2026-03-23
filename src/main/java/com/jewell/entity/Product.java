package com.jewell.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String category; // e.g., Ring, Necklace

    private Double price;

    private Double weight; // In grams

    private String material; // e.g., Gold, Silver
}
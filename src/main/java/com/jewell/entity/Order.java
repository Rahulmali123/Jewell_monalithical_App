package com.jewell.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔗 Customer Mapping
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 🔗 Product Mapping
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // 🔗 Karigar Mapping
    @ManyToOne
    @JoinColumn(name = "karigar_id")
    private KarigarService karigar;

    // ======================
    // SNAPSHOT FIELDS
    // ======================
    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "karigar_name")
    private String karigarName;

    @Column(name = "quantity")
    private Integer quantity;

    private Double goldWeight;

    @Column(name = "total_gold_weight")
    private Double totalGoldWeight;

    private Double goldRate;

    @Column(name = "labour_charge")
    private Double labourCharge;

    @Column(name = "total_amount")
    private Double totalAmount;  // Gold + Labour

    // ======================
    // NEW FIELDS
    // ======================
    private Double gst;            // GST percentage
    private Double discount;       // Discount amount
    
    @Column(name = "invoice_number")
    private String invoiceNumber;
}
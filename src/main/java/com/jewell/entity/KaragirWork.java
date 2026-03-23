package com.jewell.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class KaragirWork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String productName;

    private double issueWeight;   // Gold given
    private double returnWeight;  // Gold returned
    private double wastage;       // Loss

    private double labourCharge;

    private LocalDate issueDate;
    private LocalDate returnDate;

    // Many works belong to one Karagir
    @ManyToOne
    @JoinColumn(name = "karagir_id")
    private KarigarService karigarService;

    // ✅ NEW FIELD (IMPORTANT)
    @Column(name = "order_id")
    private Long orderId;
}
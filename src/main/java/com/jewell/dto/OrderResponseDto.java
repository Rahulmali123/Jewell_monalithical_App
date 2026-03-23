package com.jewell.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDto {

    private Long orderId;
    private String customerName;
    private String productName;
    private String karigarName;
    private Integer quantity;
    private Double goldWeight;
    private Double totalGoldWeight;
    private Double goldRate;
    private Double labourCharge;
    private Double totalAmount;
    private String invoiceNumber; // <--- add this
}
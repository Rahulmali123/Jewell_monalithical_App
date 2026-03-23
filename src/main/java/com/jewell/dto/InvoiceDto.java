package com.jewell.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceDto {

    private Long orderId;
    private String customerName;
    private String productName;
    private String karigarName;

    private Double issueWeight;
    private Double returnWeight;
    private Double wastage;
    private Double goldRate;
    private Double labourCharge;
    private Double gst;
    private Double discount;
    private Double totalAmount;

    private String invoiceNumber;  // <-- add this
}
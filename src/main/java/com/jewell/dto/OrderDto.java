package com.jewell.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto {

    private Long customerId;
    private Long productId;
    private Long karigarId;
    private Integer quantity;
    private Double gst;            // optional
    private Double discount;       // optional
    private Double labourCharge;   // optional <-- add this
}
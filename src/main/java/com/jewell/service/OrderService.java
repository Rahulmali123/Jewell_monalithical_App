package com.jewell.service;

import java.io.IOException;
import java.util.List;

import com.jewell.dto.InvoiceDto;
import com.jewell.dto.OrderDto;
import com.jewell.dto.OrderResponseDto;

import jakarta.servlet.http.HttpServletResponse;

public interface OrderService {

    OrderResponseDto createOrder(OrderDto dto);
    
    OrderResponseDto updateOrder(Long id, OrderDto dto);

    List<OrderResponseDto> getAllOrders();

    OrderResponseDto getOrderById(Long id);

    void deleteOrder(Long id);
    
    InvoiceDto getInvoice(Long orderId);

    // ✅ Add this method to the interface
    void generateInvoicePdf(Long orderId, HttpServletResponse response) throws IOException;
}
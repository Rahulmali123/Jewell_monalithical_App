package com.jewell.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jewell.dto.InvoiceDto;
import com.jewell.dto.OrderDto;
import com.jewell.dto.OrderResponseDto;
import com.jewell.service.OrderService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // =========================
    // CREATE ORDER
    // =========================
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(@RequestBody OrderDto dto) {
        OrderResponseDto response = orderService.createOrder(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // =========================
    // UPDATE ORDER
    // =========================
    @PutMapping("/{id}")
    public ResponseEntity<OrderResponseDto> updateOrder(@PathVariable Long id, @RequestBody OrderDto dto) {
        OrderResponseDto response = orderService.updateOrder(id, dto);
        return ResponseEntity.ok(response);
    }

    // =========================
    // GET ALL ORDERS
    // =========================
    @GetMapping
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        List<OrderResponseDto> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    // =========================
    // GET ORDER BY ID
    // =========================
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable Long id) {
        OrderResponseDto response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }

    // =========================
    // DELETE ORDER
    // =========================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // GET INVOICE JSON
    // =========================
    @GetMapping("/{id}/invoice")
    public ResponseEntity<InvoiceDto> getInvoice(@PathVariable Long id) {
        InvoiceDto invoice = orderService.getInvoice(id);
        return ResponseEntity.ok(invoice);
    }

    // =========================
    // DOWNLOAD INVOICE PDF
    // =========================
    @GetMapping("/{id}/invoice/pdf")
    public void downloadInvoicePdf(@PathVariable Long id, HttpServletResponse response) throws IOException {
        orderService.generateInvoicePdf(id, response);
    }
}
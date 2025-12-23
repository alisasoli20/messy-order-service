package com.example.orderservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.orderservice.dto.OrderDetailsDTO;
import com.example.orderservice.dto.OrderRequestDTO;
import com.example.orderservice.dto.OrderResponseDTO;
import com.example.orderservice.dto.PopularProductDTO;
import com.example.orderservice.dto.UpdateStatusRequestDTO;
import com.example.orderservice.dto.UpdateStatusResponseDTO;
import com.example.orderservice.model.Order;
import com.example.orderservice.service.OrderService;
import com.example.orderservice.util.OrderStatus;

@RestController
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @PostMapping("/order")
    public OrderResponseDTO makeOrder(@RequestBody OrderRequestDTO orderRequestDTO) {
        
        Order order = orderService.createOrder(orderRequestDTO);
        
        return new OrderResponseDTO(order.getId(), "Order created successfully");
    }
    
    @GetMapping("/order/{id}")
    public OrderDetailsDTO getOrder(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        
        String statusMessage;
        try {
            OrderStatus status = OrderStatus.valueOf(order.getStatus());
            statusMessage = status.getMessage();
        } catch (IllegalArgumentException e) {
            statusMessage = "Unknown status";
        }
        
        return new OrderDetailsDTO(order.getId(), statusMessage, order.getTotal());
    }
    
    @GetMapping("/analytics/popular")
    public List<PopularProductDTO> getPopularProducts() {
        return orderService.getPopularProducts();
    }
    
    @PutMapping("/order/{id}/status")
    public UpdateStatusResponseDTO updateStatus(@PathVariable Long id, @RequestBody UpdateStatusRequestDTO request) {
        orderService.updateOrderStatus(id, request.getStatus());
        return new UpdateStatusResponseDTO("Status updated successfully");
    }
}

package com.example.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderDetailsDTO {
    private Long id;
    private String statusMessage;
    private Double total;
}
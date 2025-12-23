package com.example.orderservice.dto;

import lombok.Data;

@Data
public class ItemRequestDTO {
    Long productId;
    Integer quantity;
}

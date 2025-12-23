package com.example.orderservice.dto;

import java.util.List;

import lombok.Data;

@Data
public class OrderRequestDTO {
    String customerType;
    List<ItemRequestDTO> itemsList;
}

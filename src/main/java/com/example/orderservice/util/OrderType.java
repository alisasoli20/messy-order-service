package com.example.orderservice.util;

public enum OrderType {
    VIP("VIP", 0.15),
    PREMIUM("PREMIUM", 0.10),
    REGULAR("REGULAR", 0.05),
    NEW("NEW", 0.02);

    private final String value;
    private final double discount;

    OrderType(String value, double discount) {
        this.value = value;
        this.discount = discount;
    }

    public double getDiscount() {
        return discount;
    }
}

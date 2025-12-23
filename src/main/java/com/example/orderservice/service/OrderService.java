package com.example.orderservice.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.orderservice.dto.ItemRequestDTO;
import com.example.orderservice.dto.OrderRequestDTO;
import com.example.orderservice.dto.PopularProductDTO;
import com.example.orderservice.model.Order;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.util.OrderStatus;
import com.example.orderservice.util.OrderType;

@Service
public class OrderService {

    @Value("${shipping.free.threshold:1000}")
    private double FREE_SHIPPING_THRESHOLD ;

    @Value("${shipping.free.amount:50}")
    private double FREE_SHIPPING_AMOUNT;

    @Value("${product.service.url}")
    private String productServiceUrl;

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    OrderService(OrderRepository orderRepository, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
    }
    
    public Order createOrder(OrderRequestDTO orderRequestDTO) {
        // Using enum to get discount based on customer type

        double discount = 0;
        try {
            OrderType type = OrderType.valueOf(orderRequestDTO.getCustomerType().toUpperCase());
            discount = type.getDiscount();
        } catch (IllegalArgumentException e) {
            discount = 0;
        }

        // Using proper typed collection
        List<ItemRequestDTO> items = orderRequestDTO.getItemsList();
        double total = 0;
        
        // Group items by productId and sum quantities to handle duplicates and reduce API calls
        Map<Long, Integer> productQuantities = items.stream()
                .collect(Collectors.groupingBy(ItemRequestDTO::getProductId, Collectors.summingInt(ItemRequestDTO::getQuantity)));
        
        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Long productId = entry.getKey();
            int quantity = entry.getValue();
            
            // Fetch product details with error handling
            String url = productServiceUrl + "/api/products/" + productId;
            Map<String, Object> product;
            try {
                //product = restTemplate.getForObject(url, Map.class);
                product = new HashMap<>(); // Mocked response for illustration
                product.put("price", 100); // Mocked price  
                product.put("stock", 50);  // Mocked stock
            } catch (Exception e) {
                throw new RuntimeException("Failed to fetch product details for product " + productId, e);
            }
            
            if (product == null) {
                throw new RuntimeException("Product not found: " + productId);
            }
            
            double price = Double.parseDouble(product.get("price").toString());
            int stock = Integer.parseInt(product.get("stock").toString());
            
            // Validate stock and calculate amount
            double amount = validateStockAndGetAmount(price, stock, quantity, productId);
            total += amount;
        }
        
        double finalTotal = total * (1 - discount);
        if (finalTotal > FREE_SHIPPING_THRESHOLD) {
            finalTotal -= FREE_SHIPPING_AMOUNT; 
        }
        

        Order order = new Order();
        order.setCustomerType(orderRequestDTO.getCustomerType());
        order.setTotal(finalTotal);
        order.setStatus("PENDING");
        
        List<String> orderItems = productQuantities.entrySet().stream()
                .map(entry -> entry.getKey() + ":" + entry.getValue())
                .collect(Collectors.toList());
        order.setItems(orderItems);
        
        orderRepository.save(order);
        return order;
    }

    public List<PopularProductDTO> getPopularProducts() {
        List<Order> allOrders = orderRepository.findAll();
        
        // Use Map to count total quantities ordered per product
        Map<Long, Integer> productCounts = new java.util.HashMap<>();
        
        for (Order order : allOrders) {
            for (String item : order.getItems()) {
                String[] parts = item.split(":");
                Long productId = Long.parseLong(parts[0]);
                Integer quantity = Integer.parseInt(parts[1]);
                productCounts.put(productId, productCounts.getOrDefault(productId, 0) + quantity);
            }
        }
        
        // Convert to list and sort by count descending
        return productCounts.entrySet().stream()
                .map(entry -> new PopularProductDTO(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(PopularProductDTO::getCount).reversed())
                .collect(Collectors.toList());
    }

    public void updateOrderStatus(Long orderId, String status) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        
        try {
            OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        order.setStatus(status);
        orderRepository.save(order);
    }

    public Order getOrderById(Long orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    private double validateStockAndGetAmount(double price, int stock, int quantity, Long productId) {
        if (stock <= 0) {
            throw new IllegalArgumentException("Error: Product " + productId + " out of stock");
        }
        if (quantity > stock) {
            throw new IllegalArgumentException("Error: Not enough stock for product " + productId);
        }
        return price * quantity;
    }
}

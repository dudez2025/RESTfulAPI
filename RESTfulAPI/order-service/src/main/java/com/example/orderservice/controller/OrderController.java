package com.example.orderservice.controller;

import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderItem;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final Map<Long, List<Order>> ordersByUser = new HashMap<>();
    
    public OrderController() {
        List<Order> user1Orders = Arrays.asList(
            new Order(1L, 1L, 1500.50, "RUB", Arrays.asList(
                new OrderItem("Ноутбук", 1, 1500.50)
            )),
            new Order(2L, 1L, 250.30, "RUB", Arrays.asList(
                new OrderItem("Мышь", 1, 50.30),
                new OrderItem("Клавиатура", 1, 200.00)
            ))
        );
        
        List<Order> user2Orders = Arrays.asList(
            new Order(3L, 2L, 89.99, "USD", Arrays.asList(
                new OrderItem("Книга", 2, 44.995)
            ))
        );
        
        List<Order> user3Orders = Arrays.asList(
            new Order(4L, 3L, 5000.00, "RUB", Arrays.asList(
                new OrderItem("Смартфон", 1, 5000.00)
            )),
            new Order(5L, 3L, 1200.00, "RUB", Arrays.asList(
                new OrderItem("Чехол", 2, 300.00),
                new OrderItem("Защитное стекло", 2, 300.00)
            ))
        );
        
        ordersByUser.put(1L, user1Orders);
        ordersByUser.put(2L, user2Orders);
        ordersByUser.put(3L, user3Orders);
    }
    
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        List<Order> orders = ordersByUser.get(userId);
        if (orders == null || orders.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        return ResponseEntity.ok(orders);
    }
}
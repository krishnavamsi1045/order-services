package com.example.Order.controller;



import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;


@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final List<Order> orders = new ArrayList<>();


    @GetMapping("/ping")
    public ResponseEntity<String> ping(){
        System.out.println("ping pong controller");
        return ResponseEntity.status(HttpStatus.OK).body("pong");
    }

    // Place order
    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody Order order) {

        order.setId(UUID.randomUUID());
        order.setStatus(OrderStatus.PLACED);
        order.setCreatedAt(Instant.now());

        orders.add(order);

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // Get all orders
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orders);
    }

    // Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable UUID id) {

        return orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Cancel order
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable UUID id) {

        Optional<Order> existing = orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst();

        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Order order = existing.get();

        if (order.getStatus() == OrderStatus.CANCELLED) {
            return ResponseEntity.badRequest().build();
        }

        order.setStatus(OrderStatus.CANCELLED);

        return ResponseEntity.ok(order);
    }
}
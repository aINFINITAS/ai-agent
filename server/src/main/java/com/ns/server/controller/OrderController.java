package com.ns.server.controller;

import com.ns.server.dto.OrderRequestDTO;
import com.ns.server.dto.OrderResponseDTO;
import com.ns.server.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Order Management
 * Exposes endpoints for order operations
 */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    /**
     * Place a new order
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<OrderResponseDTO> placeOrder(@RequestBody OrderRequestDTO request) {
        logger.info("Received order placement request for user: {}", request.getUserId());
        
        OrderResponseDTO response = orderService.placeOrder(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Get order by ID
     * GET /api/orders/{orderId}
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrder(@PathVariable String orderId) {
        logger.info("Fetching order: {}", orderId);
        
        OrderResponseDTO order = orderService.getOrder(orderId);
        
        return ResponseEntity.ok(order);
    }
    
    /**
     * Get all orders
     * GET /api/orders
     */
    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
        logger.info("Fetching all orders");
        
        List<OrderResponseDTO> orders = orderService.getAllOrders();
        
        return ResponseEntity.ok(orders);
    }
    
    /**
     * Get orders by user ID
     * GET /api/orders/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersByUserId(@PathVariable Long userId) {
        logger.info("Fetching orders for user: {}", userId);
        
        List<OrderResponseDTO> orders = orderService.getOrdersByUserId(userId);
        
        return ResponseEntity.ok(orders);
    }
    
    /**
     * Cancel order
     * DELETE /api/orders/{orderId}
     */
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> cancelOrder(@PathVariable String orderId) {
        logger.info("Cancelling order: {}", orderId);
        
        orderService.cancelOrder(orderId);
        
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Health check endpoint
     * GET /api/orders/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Order Service is running");
    }
}

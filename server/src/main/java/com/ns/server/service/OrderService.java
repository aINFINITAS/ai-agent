package com.ns.server.service;

import com.ns.server.client.MockServerClient;
import com.ns.server.dto.*;
import com.ns.server.exception.OrderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main Order Processing Service
 * Orchestrates the entire order placement workflow
 * This is the core service with complex business logic
 */
@Service
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    private final MockServerClient mockServerClient;
    private final OrderValidationService validationService;
    private final InventoryService inventoryService;
    private final PricingService pricingService;
    private final UserAnalyticsService analyticsService;
    
    // In-memory order storage (simulates database)
    private final Map<String, OrderResponseDTO> orderDatabase = new HashMap<>();
    
    public OrderService(MockServerClient mockServerClient,
                       OrderValidationService validationService,
                       InventoryService inventoryService,
                       PricingService pricingService,
                       UserAnalyticsService analyticsService) {
        this.mockServerClient = mockServerClient;
        this.validationService = validationService;
        this.inventoryService = inventoryService;
        this.pricingService = pricingService;
        this.analyticsService = analyticsService;
    }
    
    /**
     * Main method to place an order
     * This orchestrates the entire complex order placement process
     */
    public OrderResponseDTO placeOrder(OrderRequestDTO request) {
        logger.info("=== Starting Order Placement Process for User {} ===", request.getUserId());
        Instant orderStartTime = Instant.now();
        
        try {
            // Phase 1: Pre-Order Validation and Setup
            logger.info("Phase 1: Pre-Order Validation");
            performPreOrderChecks(request);
            
            // Phase 2: Fetch User Information
            logger.info("Phase 2: Fetching User Information");
            UserDTO user = fetchAndValidateUser(request.getUserId());
            
            // Phase 3: User Analytics and Trust Verification
            logger.info("Phase 3: Analyzing User Profile");
            UserAnalyticsService.UserAnalysisResult userAnalysis = 
                analyticsService.analyzeUser(request.getUserId());
            performTrustVerification(userAnalysis, request);
            
            // Phase 4: Product Validation and Stock Check
            logger.info("Phase 4: Validating Products and Stock");
            Map<Long, ProductDTO> productMap = inventoryService.checkStockAvailability(request);
            
            // Phase 5: Comprehensive Order Validation
            logger.info("Phase 5: Performing Comprehensive Validation");
            List<String> validationErrors = validationService.validateOrder(
                request, user, new ArrayList<>(productMap.values())
            );
            
            if (!validationErrors.isEmpty()) {
                throw new OrderException(
                    "Order validation failed: " + String.join(", ", validationErrors),
                    "VALIDATION_FAILED"
                );
            }
            
            // Phase 6: Reserve Inventory
            logger.info("Phase 6: Reserving Inventory");
            try {
                inventoryService.reserveStock(request, productMap);
            } catch (Exception e) {
                throw new OrderException(
                    "Failed to reserve inventory: " + e.getMessage(),
                    "INVENTORY_RESERVATION_FAILED"
                );
            }
            
            // Phase 7: Calculate Pricing
            logger.info("Phase 7: Calculating Pricing");
            Instant orderDate = Instant.now();
            List<OrderItemDTO> orderItems = calculateOrderItems(
                request, productMap, user, request.getCouponCode(), orderDate
            );
            
            // Phase 8: Calculate Order Totals
            logger.info("Phase 8: Calculating Order Totals");
            double subtotal = calculateSubtotal(orderItems);
            double totalDiscount = calculateTotalDiscount(orderItems);
            double totalTax = calculateTotalTax(orderItems);
            double shippingFee = pricingService.calculateShippingFee(
                orderItems, subtotal, request.getShippingAddress(), user
            );
            double grandTotal = subtotal - totalDiscount + totalTax + shippingFee;
            
            // Phase 9: Order Limit Verification
            logger.info("Phase 9: Verifying Order Limits");
            verifyOrderLimits(grandTotal, userAnalysis);
            
            // Phase 10: Warehouse Allocation
            logger.info("Phase 10: Allocating Warehouse");
            String selectedWarehouse = inventoryService.determineOptimalWarehouse(
                request, request.getShippingAddress()
            );
            Map<Long, InventoryService.WarehouseAllocation> warehouseAllocations =
                inventoryService.allocateStockFromWarehouse(request, selectedWarehouse);
            
            // Phase 11: Payment Processing Simulation
            logger.info("Phase 11: Processing Payment");
            String paymentStatus = processPayment(
                request.getPaymentMethod(), grandTotal, user
            );
            
            if (!"APPROVED".equals(paymentStatus)) {
                inventoryService.releaseReservedStock(request);
                throw new OrderException(
                    "Payment processing failed: " + paymentStatus,
                    "PAYMENT_FAILED"
                );
            }
            
            // Phase 12: Generate Order ID and Tracking
            logger.info("Phase 12: Generating Order ID and Tracking");
            String orderId = generateOrderId(user.getId(), orderDate);
            String trackingNumber = generateTrackingNumber(orderId, selectedWarehouse);
            
            // Phase 13: Calculate Delivery Estimate
            logger.info("Phase 13: Calculating Delivery Estimate");
            Instant estimatedDelivery = calculateEstimatedDelivery(
                request.getShippingAddress(), selectedWarehouse, orderDate
            );
            
            // Phase 14: Finalize Order
            logger.info("Phase 14: Finalizing Order");
            inventoryService.commitStockReduction(request);
            
            // Phase 15: Generate Warnings and Messages
            logger.info("Phase 15: Generating Order Messages");
            List<String> warnings = generateOrderWarnings(
                orderItems, productMap, request, userAnalysis
            );
            List<String> validationMessages = List.of(
                "Order validated successfully",
                "Payment processed successfully",
                "Inventory allocated from " + selectedWarehouse
            );
            
            // Phase 16: Calculate Loyalty Points
            int loyaltyPoints = pricingService.calculateLoyaltyPoints(grandTotal, user);
            String loyaltyMessage = String.format("You earned %d loyalty points!", loyaltyPoints);
            
            // Phase 17: Build Order Response
            logger.info("Phase 17: Building Order Response");
            OrderResponseDTO response = OrderResponseDTO.builder()
                .orderId(orderId)
                .userId(user.getId())
                .userEmail(user.getEmail())
                .userName(user.getName())
                .items(orderItems)
                .subtotal(subtotal)
                .discount(totalDiscount)
                .tax(totalTax)
                .shippingFee(shippingFee)
                .total(grandTotal)
                .status("CONFIRMED")
                .paymentMethod(request.getPaymentMethod())
                .shippingAddress(request.getShippingAddress())
                .billingAddress(request.getBillingAddress())
                .trackingNumber(trackingNumber)
                .orderDate(orderDate)
                .estimatedDeliveryDate(estimatedDelivery)
                .validationMessages(validationMessages)
                .warnings(warnings)
                .loyaltyPointsEarned(loyaltyMessage)
                .orderSummary(buildOrderSummary(orderItems, grandTotal, estimatedDelivery))
                .build();
            
            // Phase 18: Store Order
            logger.info("Phase 18: Storing Order");
            orderDatabase.put(orderId, response);
            
            // Phase 19: Post-Order Processing
            logger.info("Phase 19: Post-Order Processing");
            performPostOrderActions(response, user, userAnalysis);
            
            long processingTime = ChronoUnit.MILLIS.between(orderStartTime, Instant.now());
            logger.info("=== Order {} Completed Successfully in {}ms ===", 
                       orderId, processingTime);
            
            return response;
            
        } catch (OrderException e) {
            logger.error("Order placement failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error during order placement", e);
            inventoryService.releaseReservedStock(request);
            throw new OrderException(
                "Unexpected error: " + e.getMessage(),
                "SYSTEM_ERROR"
            );
        }
    }
    
    /**
     * Perform pre-order checks
     */
    private void performPreOrderChecks(OrderRequestDTO request) {
        // Check mock server health
        if (!mockServerClient.isServerHealthy()) {
            throw new OrderException(
                "Mock server is not available. Please try again later.",
                "SERVER_UNAVAILABLE"
            );
        }
        
        // Basic request validation
        if (request == null) {
            throw new OrderException("Order request cannot be null", "INVALID_REQUEST");
        }
        
        if (request.getUserId() == null) {
            throw new OrderException("User ID is required", "MISSING_USER_ID");
        }
        
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new OrderException("Order must contain at least one item", "EMPTY_ORDER");
        }
    }
    
    /**
     * Fetch and validate user
     */
    private UserDTO fetchAndValidateUser(Long userId) {
        try {
            UserDTO user = mockServerClient.getUser(userId);
            
            if (user == null) {
                throw new OrderException(
                    "User not found with ID: " + userId,
                    "USER_NOT_FOUND"
                );
            }
            
            logger.info("User found: {} ({})", user.getName(), user.getEmail());
            return user;
            
        } catch (Exception e) {
            throw new OrderException(
                "Failed to fetch user information: " + e.getMessage(),
                "USER_FETCH_FAILED"
            );
        }
    }
    
    /**
     * Perform trust verification based on user analysis
     */
    private void performTrustVerification(UserAnalyticsService.UserAnalysisResult analysis,
                                         OrderRequestDTO request) {
        if (analysis == null) {
            throw new OrderException(
                "Unable to analyze user profile",
                "ANALYSIS_FAILED"
            );
        }
        
        logger.info("User Analysis - Tier: {}, Trust Score: {}, Engagement Score: {}",
                   analysis.getUserTier(), analysis.getTrustScore(), 
                   analysis.getEngagementScore());
        
        // Low trust score check
        if (analysis.getTrustScore() < 30.0) {
            throw new OrderException(
                "Account does not meet minimum trust requirements",
                "INSUFFICIENT_TRUST"
            );
        }
        
        // New user with large order check
        if (analysis.isNewUser()) {
            logger.info("New user detected - applying additional verification");
        }
    }
    
    /**
     * Calculate order items with pricing
     */
    private List<OrderItemDTO> calculateOrderItems(OrderRequestDTO request,
                                                   Map<Long, ProductDTO> productMap,
                                                   UserDTO user, String couponCode,
                                                   Instant orderDate) {
        List<OrderItemDTO> items = new ArrayList<>();
        
        for (OrderRequestDTO.OrderItemRequest itemRequest : request.getItems()) {
            ProductDTO product = productMap.get(itemRequest.getProductId());
            
            if (product == null) {
                throw new OrderException(
                    "Product not found: " + itemRequest.getProductId(),
                    "PRODUCT_NOT_FOUND"
                );
            }
            
            OrderItemDTO item = pricingService.calculateOrderItem(
                itemRequest, product, user, couponCode, orderDate
            );
            items.add(item);
        }
        
        return items;
    }
    
    /**
     * Calculate order subtotal
     */
    private double calculateSubtotal(List<OrderItemDTO> items) {
        return items.stream()
            .mapToDouble(OrderItemDTO::getSubtotal)
            .sum();
    }
    
    /**
     * Calculate total discount
     */
    private double calculateTotalDiscount(List<OrderItemDTO> items) {
        return items.stream()
            .mapToDouble(OrderItemDTO::getDiscount)
            .sum();
    }
    
    /**
     * Calculate total tax
     */
    private double calculateTotalTax(List<OrderItemDTO> items) {
        return items.stream()
            .mapToDouble(OrderItemDTO::getTax)
            .sum();
    }
    
    /**
     * Verify order limits based on user analysis
     */
    private void verifyOrderLimits(double orderTotal, 
                                   UserAnalyticsService.UserAnalysisResult analysis) {
        double recommendedLimit = analyticsService.getRecommendedOrderLimit(analysis);
        
        logger.info("Order Total: {}, Recommended Limit: {}", orderTotal, recommendedLimit);
        
        if (orderTotal > recommendedLimit) {
            throw new OrderException(
                String.format("Order total (%.2f VND) exceeds your current limit (%.2f VND). " +
                             "Please contact support to increase your limit.",
                             orderTotal, recommendedLimit),
                "ORDER_LIMIT_EXCEEDED"
            );
        }
    }
    
    /**
     * Process payment (simulation)
     */
    private String processPayment(String paymentMethod, double amount, UserDTO user) {
        logger.info("Processing payment: {} for amount: {}", paymentMethod, amount);
        
        // Simulate payment processing delay
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Simulate payment validation
        if (amount <= 0) {
            return "INVALID_AMOUNT";
        }
        
        // Simulate different payment methods
        switch (paymentMethod.toUpperCase()) {
            case "COD":
                return "APPROVED"; // COD always approved
            case "CREDIT_CARD":
            case "DEBIT_CARD":
                // Simulate card validation
                return simulateCardPayment(amount);
            case "BANK_TRANSFER":
                return "PENDING_CONFIRMATION";
            case "E_WALLET":
            case "PAYPAL":
                return simulateOnlinePayment(amount, user);
            default:
                return "UNSUPPORTED_METHOD";
        }
    }
    
    /**
     * Simulate card payment processing
     */
    private String simulateCardPayment(double amount) {
        // Simulate 95% success rate
        if (Math.random() < 0.95) {
            return "APPROVED";
        } else {
            return "DECLINED";
        }
    }
    
    /**
     * Simulate online payment processing
     */
    private String simulateOnlinePayment(double amount, UserDTO user) {
        // VIP users have higher success rate
        double successRate = "admin".equalsIgnoreCase(user.getRole()) ? 0.99 : 0.97;
        
        if (Math.random() < successRate) {
            return "APPROVED";
        } else {
            return "INSUFFICIENT_FUNDS";
        }
    }
    
    /**
     * Generate unique order ID
     */
    private String generateOrderId(Long userId, Instant orderDate) {
        String timestamp = String.valueOf(orderDate.toEpochMilli());
        String userPart = String.format("%06d", userId);
        String randomPart = String.format("%04d", (int) (Math.random() * 10000));
        
        return String.format("ORD-%s-%s-%s", timestamp, userPart, randomPart);
    }
    
    /**
     * Generate tracking number
     */
    private String generateTrackingNumber(String orderId, String warehouse) {
        String warehouseCode = warehouse.replace("WAREHOUSE_", "").substring(0, 3);
        String orderPart = orderId.substring(orderId.length() - 8);
        String checkDigit = String.valueOf(orderPart.hashCode() % 10);
        
        return String.format("TRK-%s-%s-%s", warehouseCode, orderPart, checkDigit);
    }
    
    /**
     * Calculate estimated delivery date
     */
    private Instant calculateEstimatedDelivery(String shippingAddress, 
                                               String warehouse, Instant orderDate) {
        int baseDays = 3; // Base delivery time
        
        // Adjust based on warehouse
        if ("WAREHOUSE_CENTRAL".equals(warehouse)) {
            baseDays = 2;
        } else if ("WAREHOUSE_NORTH".equals(warehouse) || 
                   "WAREHOUSE_SOUTH".equals(warehouse)) {
            baseDays = 3;
        }
        
        // Adjust based on address
        String lowerAddress = shippingAddress.toLowerCase();
        if (lowerAddress.contains("huyện") || lowerAddress.contains("tỉnh")) {
            baseDays += 2; // Add 2 days for rural areas
        }
        
        if (lowerAddress.contains("đảo") || lowerAddress.contains("island")) {
            baseDays += 5; // Add 5 days for islands
        }
        
        // Add processing time
        baseDays += 1;
        
        return orderDate.plus(baseDays, ChronoUnit.DAYS);
    }
    
    /**
     * Generate order warnings
     */
    private List<String> generateOrderWarnings(List<OrderItemDTO> items,
                                               Map<Long, ProductDTO> productMap,
                                               OrderRequestDTO request,
                                               UserAnalyticsService.UserAnalysisResult analysis) {
        List<String> warnings = new ArrayList<>();
        
        // Low stock warnings
        warnings.addAll(inventoryService.checkLowStockWarnings(productMap, request));
        
        // New user warning
        if (analysis.isNewUser()) {
            warnings.add("New user: This is your first order. Welcome!");
        }
        
        // High value order warning
        double total = items.stream().mapToDouble(OrderItemDTO::getTotal).sum();
        if (total > 10000000) {
            warnings.add("High value order: Please verify all details carefully");
        }
        
        // Mixed category warning
        Set<String> categories = productMap.values().stream()
            .map(ProductDTO::getCategory)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        
        if (categories.size() > 3) {
            warnings.add("Multiple product categories: Shipping may be split into multiple packages");
        }
        
        return warnings;
    }
    
    /**
     * Build order summary text
     */
    private String buildOrderSummary(List<OrderItemDTO> items, double grandTotal,
                                     Instant estimatedDelivery) {
        int totalItems = items.stream()
            .mapToInt(OrderItemDTO::getQuantity)
            .sum();
        
        String itemSummary = items.stream()
            .map(item -> String.format("%s (x%d)", item.getProductName(), item.getQuantity()))
            .collect(Collectors.joining(", "));
        
        return String.format(
            "Order contains %d item(s): %s. Total: %.2f VND. " +
            "Estimated delivery: %s",
            totalItems, itemSummary, grandTotal,
            estimatedDelivery.toString()
        );
    }
    
    /**
     * Perform post-order actions
     */
    private void performPostOrderActions(OrderResponseDTO order, UserDTO user,
                                        UserAnalyticsService.UserAnalysisResult analysis) {
        logger.info("Performing post-order actions for order: {}", order.getOrderId());
        
        // Send order confirmation (simulated)
        sendOrderConfirmationEmail(order, user);
        
        // Update user statistics (simulated)
        updateUserOrderHistory(user.getId(), order.getOrderId(), order.getTotal());
        
        // Trigger inventory reorder if needed (simulated)
        checkAndTriggerInventoryReorder(order.getItems());
        
        // Schedule delivery (simulated)
        scheduleDelivery(order.getOrderId(), order.getTrackingNumber(), 
                        order.getEstimatedDeliveryDate());
        
        // Log analytics event (simulated)
        logAnalyticsEvent("ORDER_PLACED", order.getOrderId(), user.getId(), order.getTotal());
    }
    
    /**
     * Send order confirmation email (simulation)
     */
    private void sendOrderConfirmationEmail(OrderResponseDTO order, UserDTO user) {
        logger.info("Sending order confirmation email to: {}", user.getEmail());
        // In real system, this would integrate with email service
    }
    
    /**
     * Update user order history (simulation)
     */
    private void updateUserOrderHistory(Long userId, String orderId, double total) {
        logger.info("Updating order history for user: {}", userId);
        // In real system, this would update database
    }
    
    /**
     * Check and trigger inventory reorder (simulation)
     */
    private void checkAndTriggerInventoryReorder(List<OrderItemDTO> items) {
        for (OrderItemDTO item : items) {
            logger.debug("Checking reorder threshold for product: {}", item.getProductId());
            // In real system, this would check inventory levels and trigger reorders
        }
    }
    
    /**
     * Schedule delivery (simulation)
     */
    private void scheduleDelivery(String orderId, String trackingNumber, 
                                  Instant estimatedDelivery) {
        logger.info("Scheduling delivery for order: {} with tracking: {}", 
                   orderId, trackingNumber);
        // In real system, this would integrate with logistics service
    }
    
    /**
     * Log analytics event (simulation)
     */
    private void logAnalyticsEvent(String eventType, String orderId, Long userId, double value) {
        logger.info("Analytics Event: {} - Order: {}, User: {}, Value: {}", 
                   eventType, orderId, userId, value);
        // In real system, this would send to analytics platform
    }
    
    /**
     * Get order by ID
     */
    public OrderResponseDTO getOrder(String orderId) {
        OrderResponseDTO order = orderDatabase.get(orderId);
        if (order == null) {
            throw new OrderException(
                "Order not found: " + orderId,
                "ORDER_NOT_FOUND"
            );
        }
        return order;
    }
    
    /**
     * Get all orders (for admin/debugging)
     */
    public List<OrderResponseDTO> getAllOrders() {
        return new ArrayList<>(orderDatabase.values());
    }
    
    /**
     * Get orders by user ID
     */
    public List<OrderResponseDTO> getOrdersByUserId(Long userId) {
        return orderDatabase.values().stream()
            .filter(order -> order.getUserId().equals(userId))
            .collect(Collectors.toList());
    }
    
    /**
     * Cancel order (simulation)
     */
    public void cancelOrder(String orderId) {
        OrderResponseDTO order = getOrder(orderId);
        
        if ("CANCELLED".equals(order.getStatus()) || "DELIVERED".equals(order.getStatus())) {
            throw new OrderException(
                "Cannot cancel order in status: " + order.getStatus(),
                "CANCELLATION_NOT_ALLOWED"
            );
        }
        
        order.setStatus("CANCELLED");
        logger.info("Order {} cancelled", orderId);
    }
}

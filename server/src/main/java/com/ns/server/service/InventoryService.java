package com.ns.server.service;

import com.ns.server.client.MockServerClient;
import com.ns.server.dto.OrderRequestDTO;
import com.ns.server.dto.ProductDTO;
import com.ns.server.exception.OrderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service for managing inventory and stock
 * Simulates complex inventory management logic
 */
@Service
public class InventoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    
    private final MockServerClient mockServerClient;
    
    // In-memory reservation system (simulates database)
    private final Map<Long, Integer> reservedStock = new ConcurrentHashMap<>();
    
    // Warehouse locations and their stock
    private final Map<String, Map<Long, Integer>> warehouseStock = new ConcurrentHashMap<>();
    
    public InventoryService(MockServerClient mockServerClient) {
        this.mockServerClient = mockServerClient;
        initializeWarehouses();
    }
    
    /**
     * Initialize warehouse stock simulation
     */
    private void initializeWarehouses() {
        // Simulate multiple warehouse locations
        warehouseStock.put("WAREHOUSE_NORTH", new ConcurrentHashMap<>());
        warehouseStock.put("WAREHOUSE_SOUTH", new ConcurrentHashMap<>());
        warehouseStock.put("WAREHOUSE_CENTRAL", new ConcurrentHashMap<>());
        
        logger.info("Initialized {} warehouses", warehouseStock.size());
    }
    
    /**
     * Check stock availability for all items in order
     */
    public Map<Long, ProductDTO> checkStockAvailability(OrderRequestDTO request) {
        Map<Long, ProductDTO> productMap = new HashMap<>();
        
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            ProductDTO product = mockServerClient.getProduct(item.getProductId());
            
            if (product == null) {
                throw new OrderException(
                    "Product not found: " + item.getProductId(),
                    "PRODUCT_NOT_FOUND"
                );
            }
            
            productMap.put(item.getProductId(), product);
            
            // Check available stock (current stock - reserved)
            int availableStock = calculateAvailableStock(product);
            
            if (availableStock < item.getQuantity()) {
                throw new OrderException(
                    String.format("Insufficient stock for product '%s'. Available: %d, Requested: %d",
                        product.getName(), availableStock, item.getQuantity()),
                    "INSUFFICIENT_STOCK"
                );
            }
        }
        
        return productMap;
    }
    
    /**
     * Calculate available stock considering reservations
     */
    private int calculateAvailableStock(ProductDTO product) {
        int currentStock = product.getStock() != null ? product.getStock() : 0;
        int reserved = reservedStock.getOrDefault(product.getId(), 0);
        return currentStock - reserved;
    }
    
    /**
     * Reserve stock for order processing
     * This prevents overselling during concurrent orders
     */
    public synchronized void reserveStock(OrderRequestDTO request, 
                                         Map<Long, ProductDTO> products) {
        logger.info("Reserving stock for user {}", request.getUserId());
        
        // First, check if all items can be reserved
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            ProductDTO product = products.get(item.getProductId());
            int availableStock = calculateAvailableStock(product);
            
            if (availableStock < item.getQuantity()) {
                throw new OrderException(
                    "Unable to reserve stock for: " + product.getName(),
                    "RESERVATION_FAILED"
                );
            }
        }
        
        // Reserve all items
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            Long productId = item.getProductId();
            int currentReserved = reservedStock.getOrDefault(productId, 0);
            reservedStock.put(productId, currentReserved + item.getQuantity());
            
            logger.debug("Reserved {} units of product {}", item.getQuantity(), productId);
        }
    }
    
    /**
     * Commit the stock reduction after successful order
     */
    public void commitStockReduction(OrderRequestDTO request) {
        logger.info("Committing stock reduction for user {}", request.getUserId());
        
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            Long productId = item.getProductId();
            int currentReserved = reservedStock.getOrDefault(productId, 0);
            int newReserved = Math.max(0, currentReserved - item.getQuantity());
            reservedStock.put(productId, newReserved);
            
            logger.debug("Committed reduction of {} units for product {}", 
                        item.getQuantity(), productId);
        }
        
        // In a real system, this would update the database
        // For now, we're just managing the reservation map
    }
    
    /**
     * Release reserved stock (in case order fails)
     */
    public synchronized void releaseReservedStock(OrderRequestDTO request) {
        logger.info("Releasing reserved stock for user {}", request.getUserId());
        
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            Long productId = item.getProductId();
            int currentReserved = reservedStock.getOrDefault(productId, 0);
            int newReserved = Math.max(0, currentReserved - item.getQuantity());
            reservedStock.put(productId, newReserved);
            
            logger.debug("Released {} units of product {}", item.getQuantity(), productId);
        }
    }
    
    /**
     * Determine optimal warehouse for order fulfillment
     */
    public String determineOptimalWarehouse(OrderRequestDTO request, String shippingAddress) {
        logger.info("Determining optimal warehouse for shipping to: {}", shippingAddress);
        
        // Simulate warehouse selection logic based on address
        String address = shippingAddress.toLowerCase();
        
        if (address.contains("hà nội") || address.contains("hanoi") || 
            address.contains("bắc")) {
            return "WAREHOUSE_NORTH";
        } else if (address.contains("hồ chí minh") || address.contains("ho chi minh") ||
                   address.contains("sài gòn") || address.contains("nam")) {
            return "WAREHOUSE_SOUTH";
        } else {
            return "WAREHOUSE_CENTRAL";
        }
    }
    
    /**
     * Allocate stock from specific warehouse
     */
    public Map<Long, WarehouseAllocation> allocateStockFromWarehouse(
            OrderRequestDTO request, String warehouse) {
        
        Map<Long, WarehouseAllocation> allocations = new HashMap<>();
        
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            WarehouseAllocation allocation = WarehouseAllocation.builder()
                .productId(item.getProductId())
                .quantity(item.getQuantity())
                .warehouse(warehouse)
                .allocationTime(new Date())
                .status("ALLOCATED")
                .build();
            
            allocations.put(item.getProductId(), allocation);
        }
        
        logger.info("Allocated {} products from {}", allocations.size(), warehouse);
        return allocations;
    }
    
    /**
     * Check for low stock products in order
     */
    public List<String> checkLowStockWarnings(Map<Long, ProductDTO> products, 
                                              OrderRequestDTO request) {
        List<String> warnings = new ArrayList<>();
        
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            ProductDTO product = products.get(item.getProductId());
            if (product != null) {
                int availableAfterOrder = calculateAvailableStock(product) - item.getQuantity();
                
                if (availableAfterOrder < 5) {
                    warnings.add(String.format(
                        "Low stock warning: Product '%s' will have only %d units remaining",
                        product.getName(), availableAfterOrder
                    ));
                }
                
                if (availableAfterOrder == 0) {
                    warnings.add(String.format(
                        "Last items: You are purchasing the last available units of '%s'",
                        product.getName()
                    ));
                }
            }
        }
        
        return warnings;
    }
    
    /**
     * Calculate estimated restock date for products
     */
    public Map<Long, Date> calculateRestockDates(List<Long> productIds) {
        Map<Long, Date> restockDates = new HashMap<>();
        Calendar calendar = Calendar.getInstance();
        
        for (Long productId : productIds) {
            // Simulate restock calculation (5-14 days)
            calendar.setTime(new Date());
            int daysToRestock = 5 + (int) (Math.random() * 10);
            calendar.add(Calendar.DAY_OF_MONTH, daysToRestock);
            
            restockDates.put(productId, calendar.getTime());
        }
        
        return restockDates;
    }
    
    /**
     * Warehouse allocation data structure
     */
    public static class WarehouseAllocation {
        private Long productId;
        private Integer quantity;
        private String warehouse;
        private Date allocationTime;
        private String status;
        
        public static WarehouseAllocationBuilder builder() {
            return new WarehouseAllocationBuilder();
        }
        
        public static class WarehouseAllocationBuilder {
            private Long productId;
            private Integer quantity;
            private String warehouse;
            private Date allocationTime;
            private String status;
            
            public WarehouseAllocationBuilder productId(Long productId) {
                this.productId = productId;
                return this;
            }
            
            public WarehouseAllocationBuilder quantity(Integer quantity) {
                this.quantity = quantity;
                return this;
            }
            
            public WarehouseAllocationBuilder warehouse(String warehouse) {
                this.warehouse = warehouse;
                return this;
            }
            
            public WarehouseAllocationBuilder allocationTime(Date allocationTime) {
                this.allocationTime = allocationTime;
                return this;
            }
            
            public WarehouseAllocationBuilder status(String status) {
                this.status = status;
                return this;
            }
            
            public WarehouseAllocation build() {
                WarehouseAllocation allocation = new WarehouseAllocation();
                allocation.productId = this.productId;
                allocation.quantity = this.quantity;
                allocation.warehouse = this.warehouse;
                allocation.allocationTime = this.allocationTime;
                allocation.status = this.status;
                return allocation;
            }
        }
        
        // Getters
        public Long getProductId() { return productId; }
        public Integer getQuantity() { return quantity; }
        public String getWarehouse() { return warehouse; }
        public Date getAllocationTime() { return allocationTime; }
        public String getStatus() { return status; }
    }
}

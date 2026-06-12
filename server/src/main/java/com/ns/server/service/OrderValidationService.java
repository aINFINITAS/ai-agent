package com.ns.server.service;

import com.ns.server.dto.OrderRequestDTO;
import com.ns.server.dto.ProductDTO;
import com.ns.server.dto.UserDTO;
import com.ns.server.exception.OrderException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Service for validating order requests
 * Contains complex validation logic for orders
 */
@Service
public class OrderValidationService {
    
    private static final int MAX_ITEMS_PER_ORDER = 50;
    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY_PER_ITEM = 100;
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[0-9]{10,11}$"
    );
    
    /**
     * Validate the entire order request
     * Performs comprehensive validation checks
     */
    public List<String> validateOrder(OrderRequestDTO request, UserDTO user, 
                                      List<ProductDTO> products) {
        List<String> errors = new ArrayList<>();
        
        // Validate user
        errors.addAll(validateUser(request, user));
        
        // Validate items
        errors.addAll(validateItems(request));
        
        // Validate products availability
        errors.addAll(validateProductAvailability(request, products));
        
        // Validate addresses
        errors.addAll(validateAddresses(request));
        
        // Validate payment method
        errors.addAll(validatePaymentMethod(request));
        
        // Validate business rules
        errors.addAll(validateBusinessRules(request, user, products));
        
        return errors;
    }
    
    /**
     * Validate user information
     */
    private List<String> validateUser(OrderRequestDTO request, UserDTO user) {
        List<String> errors = new ArrayList<>();
        
        if (request.getUserId() == null) {
            errors.add("User ID is required");
            return errors;
        }
        
        if (user == null) {
            errors.add("User not found with ID: " + request.getUserId());
            return errors;
        }
        
        if (user.getEmail() == null || !EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
            errors.add("User must have a valid email address");
        }
        
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            errors.add("User must have a valid name");
        }
        
        return errors;
    }
    
    /**
     * Validate order items
     */
    private List<String> validateItems(OrderRequestDTO request) {
        List<String> errors = new ArrayList<>();
        
        if (request.getItems() == null || request.getItems().isEmpty()) {
            errors.add("Order must contain at least one item");
            return errors;
        }
        
        if (request.getItems().size() > MAX_ITEMS_PER_ORDER) {
            errors.add("Order cannot contain more than " + MAX_ITEMS_PER_ORDER + " items");
        }
        
        Set<Long> productIds = new HashSet<>();
        for (int i = 0; i < request.getItems().size(); i++) {
            OrderRequestDTO.OrderItemRequest item = request.getItems().get(i);
            String itemPrefix = "Item " + (i + 1) + ": ";
            
            if (item.getProductId() == null) {
                errors.add(itemPrefix + "Product ID is required");
                continue;
            }
            
            if (productIds.contains(item.getProductId())) {
                errors.add(itemPrefix + "Duplicate product ID: " + item.getProductId());
            }
            productIds.add(item.getProductId());
            
            if (item.getQuantity() == null) {
                errors.add(itemPrefix + "Quantity is required");
            } else if (item.getQuantity() < MIN_QUANTITY) {
                errors.add(itemPrefix + "Quantity must be at least " + MIN_QUANTITY);
            } else if (item.getQuantity() > MAX_QUANTITY_PER_ITEM) {
                errors.add(itemPrefix + "Quantity cannot exceed " + MAX_QUANTITY_PER_ITEM);
            }
        }
        
        return errors;
    }
    
    /**
     * Validate product availability and stock
     */
    private List<String> validateProductAvailability(OrderRequestDTO request, 
                                                     List<ProductDTO> products) {
        List<String> errors = new ArrayList<>();
        
        if (products == null) {
            errors.add("Unable to validate product availability");
            return errors;
        }
        
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            ProductDTO product = products.stream()
                .filter(p -> p.getId().equals(item.getProductId()))
                .findFirst()
                .orElse(null);
            
            if (product == null) {
                errors.add("Product not found with ID: " + item.getProductId());
                continue;
            }
            
            if (product.getStock() == null || product.getStock() < item.getQuantity()) {
                errors.add("Insufficient stock for product '" + product.getName() + 
                          "'. Available: " + (product.getStock() != null ? product.getStock() : 0) +
                          ", Requested: " + item.getQuantity());
            }
            
            if (product.getPrice() == null || product.getPrice() <= 0) {
                errors.add("Invalid price for product: " + product.getName());
            }
        }
        
        return errors;
    }
    
    /**
     * Validate shipping and billing addresses
     */
    private List<String> validateAddresses(OrderRequestDTO request) {
        List<String> errors = new ArrayList<>();
        
        if (request.getShippingAddress() == null || request.getShippingAddress().trim().isEmpty()) {
            errors.add("Shipping address is required");
        } else {
            errors.addAll(validateAddress(request.getShippingAddress(), "Shipping"));
        }
        
        if (request.getBillingAddress() == null || request.getBillingAddress().trim().isEmpty()) {
            errors.add("Billing address is required");
        } else {
            errors.addAll(validateAddress(request.getBillingAddress(), "Billing"));
        }
        
        return errors;
    }
    
    /**
     * Validate a single address
     */
    private List<String> validateAddress(String address, String type) {
        List<String> errors = new ArrayList<>();
        
        if (address.length() < 10) {
            errors.add(type + " address is too short (minimum 10 characters)");
        }
        
        if (address.length() > 500) {
            errors.add(type + " address is too long (maximum 500 characters)");
        }
        
        // Check if address contains basic required components
        String lowerAddress = address.toLowerCase();
        boolean hasNumber = address.matches(".*\\d+.*");
        boolean hasStreetIndicator = lowerAddress.contains("đường") || 
                                     lowerAddress.contains("phố") ||
                                     lowerAddress.contains("street") ||
                                     lowerAddress.contains("road");
        
        if (!hasNumber) {
            errors.add(type + " address should contain a street number");
        }
        
        return errors;
    }
    
    /**
     * Validate payment method
     */
    private List<String> validatePaymentMethod(OrderRequestDTO request) {
        List<String> errors = new ArrayList<>();
        
        if (request.getPaymentMethod() == null || request.getPaymentMethod().trim().isEmpty()) {
            errors.add("Payment method is required");
            return errors;
        }
        
        List<String> validMethods = List.of("COD", "CREDIT_CARD", "DEBIT_CARD", 
                                            "BANK_TRANSFER", "E_WALLET", "PAYPAL");
        
        if (!validMethods.contains(request.getPaymentMethod().toUpperCase())) {
            errors.add("Invalid payment method. Valid options: " + String.join(", ", validMethods));
        }
        
        return errors;
    }
    
    /**
     * Validate complex business rules
     */
    private List<String> validateBusinessRules(OrderRequestDTO request, UserDTO user,
                                               List<ProductDTO> products) {
        List<String> errors = new ArrayList<>();
        
        // Calculate total order value
        double totalValue = calculateTotalValue(request, products);
        
        // Minimum order value check
        if (totalValue < 50000) {
            errors.add("Minimum order value is 50,000 VND");
        }
        
        // Maximum order value check for new users
        if (user != null && "user".equalsIgnoreCase(user.getRole()) && totalValue > 50000000) {
            errors.add("First-time orders cannot exceed 50,000,000 VND");
        }
        
        // Check for restricted product combinations
        errors.addAll(validateProductCombinations(request, products));
        
        return errors;
    }
    
    /**
     * Calculate total order value
     */
    private double calculateTotalValue(OrderRequestDTO request, List<ProductDTO> products) {
        double total = 0.0;
        
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            ProductDTO product = products.stream()
                .filter(p -> p.getId().equals(item.getProductId()))
                .findFirst()
                .orElse(null);
            
            if (product != null && product.getPrice() != null) {
                total += product.getPrice() * item.getQuantity();
            }
        }
        
        return total;
    }
    
    /**
     * Validate product combinations
     */
    private List<String> validateProductCombinations(OrderRequestDTO request, 
                                                     List<ProductDTO> products) {
        List<String> warnings = new ArrayList<>();
        
        Set<String> categories = new HashSet<>();
        for (OrderRequestDTO.OrderItemRequest item : request.getItems()) {
            ProductDTO product = products.stream()
                .filter(p -> p.getId().equals(item.getProductId()))
                .findFirst()
                .orElse(null);
            
            if (product != null && product.getCategory() != null) {
                categories.add(product.getCategory());
            }
        }
        
        // Check if mixing electronics with other categories (business rule example)
        if (categories.contains("electronics") && categories.size() > 1) {
            warnings.add("Warning: Mixing electronics with other product categories may affect shipping time");
        }
        
        return warnings;
    }
    
    /**
     * Validate coupon code format
     */
    public boolean isValidCouponFormat(String couponCode) {
        if (couponCode == null || couponCode.trim().isEmpty()) {
            return false;
        }
        
        // Coupon format: 6-20 alphanumeric characters
        return couponCode.matches("^[A-Z0-9]{6,20}$");
    }
}

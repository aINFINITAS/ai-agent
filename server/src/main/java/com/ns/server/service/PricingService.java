package com.ns.server.service;

import com.ns.server.dto.OrderItemDTO;
import com.ns.server.dto.OrderRequestDTO;
import com.ns.server.dto.ProductDTO;
import com.ns.server.dto.UserDTO;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for calculating prices, discounts, taxes, and shipping fees
 * Contains complex pricing logic
 */
@Service
public class PricingService {
    
    private static final double TAX_RATE = 0.10; // 10% VAT
    private static final double BASE_SHIPPING_FEE = 30000.0; // 30,000 VND
    private static final double FREE_SHIPPING_THRESHOLD = 500000.0; // 500,000 VND
    private static final double WEIGHT_BASED_SHIPPING_RATE = 5000.0; // per kg
    
    // Discount tiers based on user role
    private static final Map<String, Double> ROLE_DISCOUNT_RATES = Map.of(
        "admin", 0.15,      // 15% discount
        "premium", 0.10,    // 10% discount
        "user", 0.00        // No discount
    );
    
    // Category-based discounts
    private static final Map<String, Double> CATEGORY_DISCOUNT_RATES = Map.of(
        "electronics", 0.05,  // 5% off
        "books", 0.10,        // 10% off
        "clothing", 0.15,     // 15% off
        "food", 0.00          // No discount
    );
    
    /**
     * Calculate order item with all pricing details
     */
    public OrderItemDTO calculateOrderItem(OrderRequestDTO.OrderItemRequest itemRequest,
                                          ProductDTO product, UserDTO user, 
                                          String couponCode, Instant orderDate) {
        double unitPrice = product.getPrice();
        int quantity = itemRequest.getQuantity();
        double subtotal = unitPrice * quantity;
        
        // Calculate discount
        double discount = calculateItemDiscount(
            subtotal, product, user, quantity, couponCode, orderDate
        );
        
        // Calculate tax on discounted price
        double discountedPrice = subtotal - discount;
        double tax = calculateTax(discountedPrice, product.getCategory());
        
        // Calculate total
        double total = discountedPrice + tax;
        
        return OrderItemDTO.builder()
            .productId(product.getId())
            .productName(product.getName())
            .quantity(quantity)
            .unitPrice(unitPrice)
            .subtotal(subtotal)
            .discount(discount)
            .tax(tax)
            .total(total)
            .build();
    }
    
    /**
     * Calculate discount for a single item
     * Considers multiple discount factors
     */
    private double calculateItemDiscount(double subtotal, ProductDTO product, UserDTO user,
                                        int quantity, String couponCode, Instant orderDate) {
        double totalDiscount = 0.0;
        
        // 1. Role-based discount
        double roleDiscount = calculateRoleBasedDiscount(subtotal, user);
        totalDiscount += roleDiscount;
        
        // 2. Category-based discount
        double categoryDiscount = calculateCategoryDiscount(subtotal - roleDiscount, 
                                                           product.getCategory());
        totalDiscount += categoryDiscount;
        
        // 3. Quantity-based discount (bulk discount)
        double quantityDiscount = calculateQuantityDiscount(
            subtotal - roleDiscount - categoryDiscount, quantity
        );
        totalDiscount += quantityDiscount;
        
        // 4. Time-based discount (seasonal, weekend, etc.)
        double timeDiscount = calculateTimeBasedDiscount(
            subtotal - roleDiscount - categoryDiscount - quantityDiscount, orderDate
        );
        totalDiscount += timeDiscount;
        
        // 5. Coupon discount (applied last)
        if (couponCode != null && !couponCode.isEmpty()) {
            double couponDiscount = calculateCouponDiscount(
                subtotal - roleDiscount - categoryDiscount - quantityDiscount - timeDiscount,
                couponCode
            );
            totalDiscount += couponDiscount;
        }
        
        // Ensure discount doesn't exceed subtotal
        return Math.min(totalDiscount, subtotal * 0.90); // Max 90% discount
    }
    
    /**
     * Calculate role-based discount
     */
    private double calculateRoleBasedDiscount(double price, UserDTO user) {
        if (user == null || user.getRole() == null) {
            return 0.0;
        }
        
        double discountRate = ROLE_DISCOUNT_RATES.getOrDefault(
            user.getRole().toLowerCase(), 0.0
        );
        
        return price * discountRate;
    }
    
    /**
     * Calculate category-based discount
     */
    private double calculateCategoryDiscount(double price, String category) {
        if (category == null) {
            return 0.0;
        }
        
        double discountRate = CATEGORY_DISCOUNT_RATES.getOrDefault(
            category.toLowerCase(), 0.0
        );
        
        return price * discountRate;
    }
    
    /**
     * Calculate quantity-based discount (bulk discount)
     */
    private double calculateQuantityDiscount(double price, int quantity) {
        if (quantity >= 20) {
            return price * 0.15; // 15% off for 20+ items
        } else if (quantity >= 10) {
            return price * 0.10; // 10% off for 10-19 items
        } else if (quantity >= 5) {
            return price * 0.05; // 5% off for 5-9 items
        }
        return 0.0;
    }
    
    /**
     * Calculate time-based discount
     */
    private double calculateTimeBasedDiscount(double price, Instant orderDate) {
        if (orderDate == null) {
            return 0.0;
        }
        
        DayOfWeek dayOfWeek = orderDate.atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
                                      .getDayOfWeek();
        
        // Weekend discount
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return price * 0.05; // 5% weekend discount
        }
        
        // Happy hour discount (example: Tuesdays)
        if (dayOfWeek == DayOfWeek.TUESDAY) {
            return price * 0.08; // 8% Tuesday special
        }
        
        return 0.0;
    }
    
    /**
     * Calculate coupon discount
     * Simulates different coupon types
     */
    private double calculateCouponDiscount(double price, String couponCode) {
        // Simulate different coupon types based on code pattern
        if (couponCode.startsWith("WELCOME")) {
            return price * 0.20; // 20% welcome discount
        } else if (couponCode.startsWith("VIP")) {
            return price * 0.25; // 25% VIP discount
        } else if (couponCode.startsWith("SAVE")) {
            return Math.min(100000.0, price * 0.10); // 10% or 100k max
        } else if (couponCode.startsWith("FLASH")) {
            return price * 0.30; // 30% flash sale
        } else if (couponCode.length() >= 8) {
            return price * 0.05; // 5% generic discount
        }
        
        return 0.0;
    }
    
    /**
     * Calculate tax based on category and location
     */
    private double calculateTax(double price, String category) {
        // Different tax rates for different categories
        double taxRate = TAX_RATE;
        
        if ("food".equalsIgnoreCase(category)) {
            taxRate = 0.05; // Lower tax for food
        } else if ("books".equalsIgnoreCase(category)) {
            taxRate = 0.00; // No tax for books
        } else if ("electronics".equalsIgnoreCase(category)) {
            taxRate = 0.12; // Higher tax for electronics
        }
        
        return price * taxRate;
    }
    
    /**
     * Calculate shipping fee based on order details
     */
    public double calculateShippingFee(List<OrderItemDTO> items, double orderTotal,
                                      String shippingAddress, UserDTO user) {
        // Free shipping threshold check
        if (orderTotal >= FREE_SHIPPING_THRESHOLD) {
            return 0.0;
        }
        
        // Base shipping fee
        double shippingFee = BASE_SHIPPING_FEE;
        
        // Weight-based calculation (estimate 0.5kg per item)
        int totalItems = items.stream()
            .mapToInt(OrderItemDTO::getQuantity)
            .sum();
        double estimatedWeight = totalItems * 0.5; // kg
        shippingFee += estimatedWeight * WEIGHT_BASED_SHIPPING_RATE;
        
        // Distance-based calculation (simulate based on address)
        double distanceMultiplier = calculateDistanceMultiplier(shippingAddress);
        shippingFee *= distanceMultiplier;
        
        // Remote area surcharge
        if (isRemoteArea(shippingAddress)) {
            shippingFee += 50000.0; // 50,000 VND surcharge
        }
        
        // User role discount on shipping
        if (user != null && "admin".equalsIgnoreCase(user.getRole())) {
            shippingFee *= 0.5; // 50% off shipping for admins
        }
        
        return Math.round(shippingFee);
    }
    
    /**
     * Calculate distance multiplier based on address
     */
    private double calculateDistanceMultiplier(String address) {
        if (address == null) {
            return 1.0;
        }
        
        String lowerAddress = address.toLowerCase();
        
        // Inner city
        if (lowerAddress.contains("quận 1") || lowerAddress.contains("district 1") ||
            lowerAddress.contains("hà nội") || lowerAddress.contains("hanoi")) {
            return 1.0;
        }
        
        // Suburbs
        if (lowerAddress.contains("quận") || lowerAddress.contains("district")) {
            return 1.3;
        }
        
        // Outer areas
        if (lowerAddress.contains("huyện") || lowerAddress.contains("tỉnh") ||
            lowerAddress.contains("province")) {
            return 1.8;
        }
        
        // Default multiplier
        return 1.5;
    }
    
    /**
     * Check if address is in remote area
     */
    private boolean isRemoteArea(String address) {
        if (address == null) {
            return false;
        }
        
        String lowerAddress = address.toLowerCase();
        List<String> remoteKeywords = List.of(
            "huyện đảo", "đảo", "island", "miền núi", "vùng sâu", 
            "vùng xa", "highland", "mountain"
        );
        
        return remoteKeywords.stream()
            .anyMatch(lowerAddress::contains);
    }
    
    /**
     * Calculate loyalty points earned from order
     */
    public int calculateLoyaltyPoints(double orderTotal, UserDTO user) {
        // Base: 1 point per 10,000 VND
        int basePoints = (int) (orderTotal / 10000);
        
        // Multiplier based on user role
        double multiplier = 1.0;
        if (user != null && user.getRole() != null) {
            switch (user.getRole().toLowerCase()) {
                case "admin":
                    multiplier = 3.0;
                    break;
                case "premium":
                    multiplier = 2.0;
                    break;
                default:
                    multiplier = 1.0;
            }
        }
        
        return (int) (basePoints * multiplier);
    }
}

package com.ns.server.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Order Response Data Transfer Object
 * Returned after successful order placement
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDTO {
    private String orderId;
    private Long userId;
    private String userEmail;
    private String userName;
    private List<OrderItemDTO> items;
    private Double subtotal;
    private Double discount;
    private Double tax;
    private Double shippingFee;
    private Double total;
    private String status;
    private String paymentMethod;
    private String shippingAddress;
    private String billingAddress;
    private String trackingNumber;
    private Instant orderDate;
    private Instant estimatedDeliveryDate;
    private List<String> validationMessages;
    private List<String> warnings;
    private String loyaltyPointsEarned;
    private String orderSummary;
}

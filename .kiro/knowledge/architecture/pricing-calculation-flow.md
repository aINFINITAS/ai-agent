---
title: Pricing Calculation Flow
category: architecture
project: ai-agent
service: PricingService
tags: [flow, pricing, discounts, taxation, shipping]
last_updated: 2026-06-13
source: server/src/main/java/com/ns/server/service/PricingService.java
---

# Pricing Calculation Flow

## Overview

The Pricing Calculation Flow implements a sophisticated multi-layer discount system with category-based taxation and intelligent shipping fee calculation.

**Entry Point:** `PricingService.calculateOrderItem(...)`
**Duration:** ~50ms per item
**Dependencies:** None (pure calculation)

## Flow Diagram

```
calculateOrderItem(item, product, user, coupon, date)
  ↓
Calculate Base Subtotal (price × quantity)
  ↓
Calculate Multi-Layer Discount
  ├─ Layer 1: Role-based Discount
  ├─ Layer 2: Category-based Discount
  ├─ Layer 3: Quantity-based Discount
  ├─ Layer 4: Time-based Discount
  └─ Layer 5: Coupon Discount
  ↓
Apply Discount (max 90% cap)
  ↓
Calculate Tax (category-specific rates)
  ↓
Calculate Final Total
  ↓
Return OrderItemDTO
```

## Discount Layers

### Layer 1: Role-Based Discount

**Discount Rates:**
- Admin: 15%
- Premium: 10%
- User: 0%

**Applied To:** Original price

### Layer 2: Category-Based Discount

**Discount Rates:**
- Electronics: 5%
- Books: 10%
- Clothing: 15%
- Food: 0%

**Applied To:** Price after role discount

### Layer 3: Quantity-Based Discount

**Discount Tiers:**
- 20+ items: 15%
- 10-19 items: 10%
- 5-9 items: 5%
- < 5 items: 0%

**Applied To:** Price after role and category discounts

### Layer 4: Time-Based Discount

**Discount Rates:**
- Saturday/Sunday: 5% weekend
- Tuesday: 8% happy hour
- Other days: 0%

**Applied To:** Price after role, category, and quantity discounts

### Layer 5: Coupon Discount

**Coupon Types:**
- WELCOME*: 20% new customer
- VIP*: 25% loyalty
- FLASH*: 30% flash sale
- SAVE*: 10% or 100,000 VND max
- Generic (8+ chars): 5%

**Applied To:** Price after all other discounts

### Discount Cap

**Maximum:** 90% of original price

## Tax Calculation

**Tax Rates by Category:**
- Electronics: 12% VAT
- Standard: 10% VAT
- Food: 5% VAT
- Books: 0% VAT (exempt)

**Applied To:** Price after ALL discounts

## Shipping Fee Calculation

### Free Shipping
Orders ≥ 500,000 VND get free shipping

### Components
1. **Base Fee:** 30,000 VND
2. **Weight Fee:** 0.5 kg/item × 5,000 VND/kg
3. **Distance Multiplier:**
   - Inner city: 1.0x
   - Suburbs: 1.3x
   - Outer areas: 1.8x
   - Default: 1.5x
4. **Remote Surcharge:** +50,000 VND (islands, mountains)
5. **Admin Discount:** 50% off shipping

### Example Calculation

**Scenario:** 10 items, Đảo Phú Quốc, Premium user
```
Base: 30,000 VND
Weight: 10 × 0.5 × 5,000 = 25,000 VND
Subtotal: 55,000 VND
Distance: 55,000 × 1.8 = 99,000 VND
Remote: +50,000 VND = 149,000 VND
Role: No discount (Premium)
Final: 149,000 VND
```

## Loyalty Points Calculation

**Base Rate:** 1 point per 10,000 VND

**Role Multipliers:**
- Admin: 3.0x
- Premium: 2.0x
- Standard: 1.0x

**Example:**
```
Premium user, 2,000,000 VND order:
(2,000,000 / 10,000) × 2.0 = 400 points
```

## Performance

| Operation | Time |
|-----------|------|
| Discount calculation | ~30ms |
| Tax calculation | ~5ms |
| Shipping calculation | ~15ms |
| Loyalty points | ~1ms |
| **Total** | **~50ms** |

## Integration Points

**Called By:** OrderService (Phase 7, 8)

**Dependencies:** UserDTO, ProductDTO, OrderItemDTO

## Related Flows

- [Order Placement Flow](order-placement-flow.md)
- [User Analytics Flow](user-analytics-flow.md)

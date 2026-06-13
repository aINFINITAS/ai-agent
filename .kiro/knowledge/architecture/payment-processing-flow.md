---
title: Payment Processing Flow
category: architecture
project: ai-agent
service: OrderService
tags: [flow, payment, simulation, methods]
last_updated: 2026-06-13
source: server/src/main/java/com/ns/server/service/OrderService.java (processPayment)
---

# Payment Processing Flow

## Overview

The Payment Processing Flow simulates payment gateway integration with different payment methods and success rates.

**Entry Point:** `OrderService.processPayment(paymentMethod, amount, user)`
**Duration:** ~500ms (simulated)
**Phase:** 11 in Order Placement Flow

## Flow Diagram

```
processPayment(method, amount, user)
  ↓
Simulate processing delay (500ms)
  ↓
Validate amount > 0
  ↓
Route to payment method handler
  ├─ COD → Always approve
  ├─ CREDIT_CARD → Simulate card
  ├─ DEBIT_CARD → Simulate card
  ├─ BANK_TRANSFER → Pending
  └─ E_WALLET/PAYPAL → Simulate online
  ↓
Return payment status
```

## Payment Methods

### COD (Cash on Delivery)

**Success Rate:** 100%
**Processing Time:** Instant
**Status:** APPROVED

**Logic:**
```java
case "COD":
    return "APPROVED";
```

**Use Case:** Always approved for logistics handling

### Credit Card / Debit Card

**Success Rate:** 95%
**Processing Time:** ~500ms
**Status:** APPROVED or DECLINED

**Logic:**
```java
if (Math.random() < 0.95) {
    return "APPROVED";
} else {
    return "DECLINED";
}
```

**Simulates:** Card validation, insufficient funds, expired cards

### Bank Transfer

**Success Rate:** N/A (manual confirmation)
**Processing Time:** ~500ms
**Status:** PENDING_CONFIRMATION

**Logic:**
```java
case "BANK_TRANSFER":
    return "PENDING_CONFIRMATION";
```

**Use Case:** Requires manual confirmation workflow

### E-Wallet / PayPal

**Success Rate:** 97-99% (role-based)
**Processing Time:** ~500ms
**Status:** APPROVED or INSUFFICIENT_FUNDS

**Logic:**
```java
double successRate = "admin".equals(user.getRole()) ? 0.99 : 0.97;
if (Math.random() < successRate) {
    return "APPROVED";
} else {
    return "INSUFFICIENT_FUNDS";
}
```

**Simulates:** VIP users have higher success rate

## Payment Status Codes

| Status | Meaning | Action |
|--------|---------|--------|
| APPROVED | Payment successful | Proceed with order |
| DECLINED | Card declined | Release stock, notify user |
| PENDING_CONFIRMATION | Awaiting bank | Hold order, send instructions |
| INSUFFICIENT_FUNDS | Not enough balance | Release stock, suggest alternatives |
| INVALID_AMOUNT | Amount <= 0 | Reject order |
| UNSUPPORTED_METHOD | Unknown method | Reject order |

## Payment Validation

### Amount Validation

**Rule:** Amount must be > 0

**Logic:**
```java
if (amount <= 0) {
    return "INVALID_AMOUNT";
}
```

### Method Validation

**Supported Methods:**
- COD
- CREDIT_CARD
- DEBIT_CARD
- BANK_TRANSFER
- E_WALLET
- PAYPAL

**Unsupported returns:** UNSUPPORTED_METHOD

## Integration with Order Flow

### On Success (APPROVED)
```
Payment approved
  ↓
Continue to Phase 12 (Order ID generation)
  ↓
Complete order
```

### On Failure (DECLINED, INSUFFICIENT_FUNDS)
```
Payment failed
  ↓
Release reserved stock
  ↓
Throw OrderException (PAYMENT_FAILED)
  ↓
Return error to user
```

### On Pending (PENDING_CONFIRMATION)
```
Payment pending
  ↓
Create order with PENDING status
  ↓
Send payment instructions
  ↓
Wait for manual confirmation
```

## Simulation Details

### Processing Delay

**Simulated Delay:** 500ms

**Purpose:** Mimic real payment gateway latency

**Implementation:**
```java
try {
    Thread.sleep(500);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

### Success Rate Configuration

**Credit/Debit Cards:** 95%
- Simulates occasional card issues
- Random failure for testing

**E-Wallets:** 97-99%
- Higher success rate for admins (99%)
- Standard users (97%)
- Simulates balance issues

## Error Handling

### Payment Failed Exception

**Error Code:** PAYMENT_FAILED

**Message Format:**
```
"Payment processing failed: {status}"
```

**Rollback Actions:**
1. Release reserved inventory
2. Log payment failure
3. Return error to user

### Retry Strategy

**Current:** No automatic retry
**Production:** Should implement:
- Retry for transient failures
- Maximum retry attempts
- Exponential backoff

## Performance Characteristics

| Operation | Time |
|-----------|------|
| COD | ~500ms (delay only) |
| Card payment | ~500ms (delay + processing) |
| Bank transfer | ~500ms (delay only) |
| E-wallet | ~500ms (delay + processing) |

## Production Considerations

### Real Payment Gateway Integration

**Required:**
1. Payment gateway SDK/API
2. Secure credential storage
3. PCI compliance
4. Transaction logging
5. Webhook handlers for async confirmations
6. Refund handling
7. Currency conversion
8. Fraud detection

### Security Requirements

**Must Implement:**
- SSL/TLS encryption
- Tokenization for card data
- 3D Secure for cards
- IP whitelisting
- Request signing
- Rate limiting
- Audit logging

## Related Flows

- [Order Placement Flow](order-placement-flow.md) - Uses payment in Phase 11
- [Inventory Management Flow](inventory-management-flow.md) - Rollback on failure

## Monitoring & Logging

**Key Logs:**
```
Processing payment: CREDIT_CARD for amount: 1500000
Payment processed: APPROVED
```

**Metrics to Track:**
- Success rate by method
- Average processing time
- Failure reasons distribution
- Retry attempts
- Fraud detection rate

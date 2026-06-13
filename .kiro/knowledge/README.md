---
title: Knowledge Repository Index
category: reference
project: ai-agent
tags: [index, documentation, flows]
last_updated: 2026-06-13
source: .kiro/knowledge/
---

# Knowledge Repository

## Overview

This knowledge repository contains structured documentation for all system flows, architecture decisions, implementation details, and troubleshooting guides.

**Purpose:** Enable humans, AI agents, semantic search, and RAG pipelines to understand the system

**Structure:** Organized by category for optimal retrieval

## Directory Structure

```
.kiro/knowledge/
├── architecture/        # System flows and architecture
├── implementation/      # Implementation guides  
├── troubleshooting/     # Problem resolution
├── decisions/          # Architecture decisions
├── references/         # Reference documentation
├── services/           # Service documentation
├── systems/            # System overviews
├── current-focus/      # Active work context
├── playbooks/          # Operational procedures
└── generated/          # Auto-generated docs
```

## Architecture Flows

### Core Business Flows

1. **[Order Placement Flow](architecture/order-placement-flow.md)**
   - 19-phase order processing pipeline
   - Complete order lifecycle from validation to fulfillment
   - ~2-3 seconds end-to-end
   - **Keywords:** order, processing, validation, payment, fulfillment

2. **[User Analytics Flow](architecture/user-analytics-flow.md)**
   - User behavior analysis and profiling
   - Trust score and engagement calculation
   - Order limit determination
   - **Keywords:** analytics, trust, engagement, profiling, scoring

3. **[Pricing Calculation Flow](architecture/pricing-calculation-flow.md)**
   - Multi-layer discount system (5 layers)
   - Category-based taxation
   - Intelligent shipping fees
   - **Keywords:** pricing, discounts, tax, shipping, calculation

4. **[Inventory Management Flow](architecture/inventory-management-flow.md)**
   - Stock availability checking
   - Thread-safe reservation system
   - Stock commitment and rollback
   - **Keywords:** inventory, stock, reservation, warehouse, concurrency

5. **[Payment Processing Flow](architecture/payment-processing-flow.md)**
   - Payment method handling
   - Success rate simulation
   - Payment gateway integration patterns
   - **Keywords:** payment, gateway, simulation, methods

6. **[Warehouse Allocation Flow](architecture/warehouse-allocation-flow.md)**
   - Optimal warehouse selection
   - Region-based allocation
   - Delivery time optimization
   - **Keywords:** warehouse, allocation, logistics, delivery

## Flow Relationships

### Primary Flow
```
Order Placement Flow (orchestrator)
├─ Phase 3: User Analytics Flow
├─ Phase 4: Inventory Management Flow (check)
├─ Phase 6: Inventory Management Flow (reserve)
├─ Phase 7: Pricing Calculation Flow (items)
├─ Phase 8: Pricing Calculation Flow (shipping)
├─ Phase 10: Warehouse Allocation Flow
├─ Phase 11: Payment Processing Flow
└─ Phase 14: Inventory Management Flow (commit)
```

### Flow Dependencies
```
User Analytics Flow
  ↓ (provides role, tier, trust score)
Pricing Calculation Flow
  ↓ (role-based discounts)
Order Total
  ↓ (compared against)
User Analytics Flow
  ↓ (recommended order limit)
```

## Quick Reference

### By Use Case

**Need to understand order processing?**
→ Start with [Order Placement Flow](architecture/order-placement-flow.md)

**Need to calculate pricing?**
→ See [Pricing Calculation Flow](architecture/pricing-calculation-flow.md)

**Need to manage inventory?**
→ Check [Inventory Management Flow](architecture/inventory-management-flow.md)

**Need to analyze users?**
→ Read [User Analytics Flow](architecture/user-analytics-flow.md)

**Need to handle payments?**
→ Review [Payment Processing Flow](architecture/payment-processing-flow.md)

**Need to allocate warehouses?**
→ Study [Warehouse Allocation Flow](architecture/warehouse-allocation-flow.md)

### By Phase in Order Flow

| Phase | Flow Document |
|-------|---------------|
| 1 | Order Placement - Pre-Order Validation |
| 2 | Order Placement - User Fetching |
| 3 | [User Analytics Flow](architecture/user-analytics-flow.md) |
| 4 | [Inventory Management Flow](architecture/inventory-management-flow.md) - Availability |
| 5 | Order Placement - Comprehensive Validation |
| 6 | [Inventory Management Flow](architecture/inventory-management-flow.md) - Reservation |
| 7 | [Pricing Calculation Flow](architecture/pricing-calculation-flow.md) - Items |
| 8 | [Pricing Calculation Flow](architecture/pricing-calculation-flow.md) - Totals |
| 9 | Order Placement - Order Limit Verification |
| 10 | [Warehouse Allocation Flow](architecture/warehouse-allocation-flow.md) |
| 11 | [Payment Processing Flow](architecture/payment-processing-flow.md) |
| 12 | Order Placement - Order ID Generation |
| 13 | Order Placement - Delivery Estimation |
| 14 | [Inventory Management Flow](architecture/inventory-management-flow.md) - Commitment |
| 15 | Order Placement - Warning Generation |
| 16 | [Pricing Calculation Flow](architecture/pricing-calculation-flow.md) - Loyalty |
| 17 | Order Placement - Response Building |
| 18 | Order Placement - Order Storage |
| 19 | Order Placement - Post-Order Actions |

### By Service

**OrderService:**
- [Order Placement Flow](architecture/order-placement-flow.md)
- [Payment Processing Flow](architecture/payment-processing-flow.md)

**UserAnalyticsService:**
- [User Analytics Flow](architecture/user-analytics-flow.md)

**PricingService:**
- [Pricing Calculation Flow](architecture/pricing-calculation-flow.md)

**InventoryService:**
- [Inventory Management Flow](architecture/inventory-management-flow.md)
- [Warehouse Allocation Flow](architecture/warehouse-allocation-flow.md)

## Performance Summary

| Flow | Duration | Type |
|------|----------|------|
| Order Placement (complete) | ~2,315ms | Mixed |
| User Analytics | ~500ms | External API |
| Pricing Calculation | ~50ms/item | CPU |
| Inventory Check | ~500ms | External API |
| Inventory Reservation | ~30ms | CPU + Lock |
| Payment Processing | ~500ms | Simulated |
| Warehouse Allocation | ~50ms | CPU |

## Document Standards

### Metadata Format
All documents include frontmatter:
```yaml
---
title: Flow Name
category: architecture|implementation|troubleshooting|decision|reference
project: ai-agent
service: ServiceName
tags: [keyword1, keyword2, keyword3]
last_updated: YYYY-MM-DD
source: path/to/source/code
---
```

### Content Structure
1. Overview with entry point and dependencies
2. Flow diagram (ASCII art)
3. Detailed phase/step descriptions
4. Examples and calculations
5. Integration points
6. Performance characteristics
7. Error handling
8. Related flows
9. Monitoring & logging

## Maintenance

### When to Update

**Update flow documentation when:**
- APIs change
- Business logic changes
- New phases added
- Integration points change
- Performance characteristics change

**Document metadata:**
- Update `last_updated` field
- Update `source` if file moved
- Add new tags if applicable

## Vector Database & Semantic Search

### LanceDB Implementation

A local semantic search system for retrieving relevant documentation across services.

**Quick Links:**
- **[Quick Start Guide](references/lancedb-quick-start.md)** - Get started in 5 minutes
- **[Architecture](architecture/lancedb-semantic-search.md)** - System design and components
- **[Implementation Guide](implementation/lancedb-implementation.md)** - Full implementation details
- **[Rebuild Playbook](playbooks/lancedb-rebuild.md)** - Index maintenance procedures
- **[Search Configuration](references/lancedb-search-config.md)** - Tuning and optimization
- **[Troubleshooting](troubleshooting/lancedb-issues.md)** - Common issues and solutions
- **[Technology Decision](decisions/lancedb-technology-choice.md)** - Why LanceDB
- **[Future Enhancements](references/lancedb-future-enhancements.md)** - Roadmap

**Key Features:**
- Semantic search across documentation
- Service-aware filtering
- Bilingual support (English/Vietnamese)
- Local embedding model (multilingual-e5-base)
- Efficient chunking (800 tokens, 100 overlap)
- Sub-second search latency
- Easy rebuild process

**Integration with Agent:**
1. CodeGraph → Code structure
2. LanceDB → Documentation knowledge
3. Memory → Historical context

**Success Criteria:**
- ✅ Search latency < 1 second
- ✅ Index 50k+ chunks
- ✅ Service filtering
- ✅ Rebuild < 30 minutes
- ✅ Memory < 2GB

## Search Keywords

### Business Operations
order, payment, pricing, inventory, stock, warehouse, shipping, discount, tax

### Technical Operations
flow, process, pipeline, phase, step, calculation, validation, reservation

### Data & Metrics
analytics, trust, engagement, score, tier, limit, performance, duration

### Integration
api, external, service, dependency, integration, mock-server

### Vector Database & RAG
lancedb, semantic-search, embeddings, vector, rag, retrieval, chunking, indexing, reranking

### Quality
error, exception, rollback, concurrency, thread-safe, validation

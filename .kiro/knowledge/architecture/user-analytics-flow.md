---
title: User Analytics Flow
category: architecture
project: ai-agent
service: UserAnalyticsService
tags: [flow, analytics, trust-scoring, user-profiling]
last_updated: 2026-06-13
source: server/src/main/java/com/ns/server/service/UserAnalyticsService.java
---

# User Analytics Flow

## Overview

The User Analytics Flow analyzes user behavior and engagement to calculate trust metrics used for order limit determination and risk assessment.

**Entry Point:** `UserAnalyticsService.analyzeUser(Long userId)`
**Duration:** ~500ms
**Dependencies:** MockServerClient

## Flow Diagram

```
analyzeUser(userId)
  ↓
Fetch User Data (Mock Server)
  ↓
Fetch User Posts (Mock Server)
  ↓
Fetch All Comments → Filter by User
  ↓
Calculate Engagement Score
  ↓
Calculate Trust Score
  ↓
Determine User Tier
  ↓
Calculate Account Age
  ↓
Calculate Activity Frequency
  ↓
Build Analysis Result
  ↓
Return UserAnalysisResult
```

## Data Collection Phase

### Step 1: Fetch User Data
**API Call:** `mockServerClient.getUser(userId)`

**Retrieved:**
- User ID
- Name
- Email
- Role (admin, premium, user)
- Phone
- Address
- Created At timestamp

### Step 2: Fetch User Posts
**API Call:** `mockServerClient.getPostsByUserId(userId)`

**Retrieved:**
- Post ID
- Title
- Body
- Views count
- Created At timestamp

### Step 3: Fetch User Comments
**API Call:** `mockServerClient.getAllComments()` + Filter

**Retrieved:**
- Comment ID
- Post ID
- Body text
- Created At timestamp

**Filter:** Comments where `userId` matches

## Calculation Phase

### Engagement Score Calculation

**Formula Components:**
1. **Post Value:** `posts.count × 10.0`
2. **Comment Value:** `comments.count × 3.0`
3. **View Bonus:** `totalViews × 0.1`
4. **Recent Activity Bonus:** `recentPosts(last30days) × 5.0`

**Normalization:** Capped at 100.0

**Example:**
```
User with:
- 8 posts (8 × 10 = 80 points)
- 15 comments (15 × 3 = 45 points)
- 500 total views (500 × 0.1 = 50 points)
- 5 recent posts (5 × 5 = 25 points)
Total = 200 points → Normalized to 100.0
```

### Trust Score Calculation

**Base Score:** 50.0

**Bonus Components:**
1. **Account Age Bonus** (max 20 points)
   - `Math.min(20.0, accountAgeDays × 0.1)`
   - Example: 180 days = 18 points

2. **Engagement Bonus** (max 20 points)
   - `Math.min(20.0, engagementScore × 0.2)`
   - Example: 85 engagement = 17 points

3. **Role Bonus**
   - Admin: +20 points
   - Premium: +10 points
   - User: +0 points

4. **Activity Consistency Bonus** (max 10 points)
   - Both posts AND comments: +10 points
   - Either posts OR comments: +5 points
   - Neither: +0 points

**Maximum:** 100.0

**Example:**
```
Premium user (180 days old, 85 engagement, has both posts and comments):
50 (base) + 18 (age) + 17 (engagement) + 10 (premium) + 10 (consistency)
= 105 → Capped at 100.0
```

### User Tier Determination

**Logic:**
1. **Admin Role** → PLATINUM (automatic)
2. **Combined Score** = (engagementScore + trustScore) / 2
   - Score ≥ 80 → GOLD
   - Score ≥ 60 → SILVER
   - Score ≥ 40 → BRONZE
   - Score < 40 → STANDARD

**Example:**
```
Engagement: 75, Trust: 85
Combined: (75 + 85) / 2 = 80
Tier: GOLD
```

### Account Age Calculation

**Formula:**
```java
ChronoUnit.DAYS.between(user.createdAt, Instant.now())
```

**Used For:**
- Trust score calculation
- New user detection (< 30 days)
- Order limit adjustment

### Activity Frequency Calculation

**Formula:**
```
totalActivities / daysSinceFirstActivity
```

**Process:**
1. Count total posts + comments
2. Find earliest activity timestamp
3. Calculate days since first activity
4. Divide total by days

**Example:**
```
45 activities over 90 days = 0.5 activities/day
```

## Result Construction

### UserAnalysisResult Object

**Contains:**
- **User Identity**
  - userId, userName, userEmail, userRole

- **Activity Metrics**
  - totalPosts, totalComments, totalEngagement
  - accountAgeDays, activityFrequency

- **Calculated Scores**
  - engagementScore (0-100)
  - trustScore (0-100)

- **Classification**
  - userTier (PLATINUM/GOLD/SILVER/BRONZE/STANDARD)
  - isActiveUser (totalEngagement > 0)
  - isNewUser (accountAgeDays < 30)
  - isVipUser (role == admin)

## Derived Calculations

### Order Limit Recommendation

**Entry Point:** `getRecommendedOrderLimit(UserAnalysisResult analysis)`

**Base Limit:** 1,000,000 VND

**Multipliers:**
1. **Trust Multiplier:** `trustScore / 50.0` (1.0x to 2.0x)

2. **Account Age Multiplier:**
   - > 365 days: 5.0x
   - > 180 days: 3.0x
   - > 90 days: 2.0x
   - < 90 days: 1.0x

3. **Tier Multiplier:**
   - PLATINUM: 10.0x
   - GOLD: 5.0x
   - SILVER: 2.5x
   - BRONZE: 1.5x
   - STANDARD: 1.0x

**Example:**
```
GOLD user, 200 days old, trust score 85:
1,000,000 × (85/50) × 3.0 × 5.0
= 1,000,000 × 1.7 × 3.0 × 5.0
= 25,500,000 VND
```

### Promotion Eligibility

**Entry Point:** `isEligibleForPromotion(UserAnalysisResult analysis)`

**Eligible If:**
- VIP user (admin role), OR
- New user (< 30 days), OR
- Active user with trust score ≥ 70, OR
- GOLD or PLATINUM tier

## Error Handling

### Null Checks
- Returns null if user not found
- Handles null `createdAt` gracefully (defaults to 0 days)
- Handles null views (defaults to 0)

### Edge Cases
- Zero activities: Returns valid result with 0 scores
- Very new account: Valid result with low scores
- No posts but has comments: Still calculates properly
- No activity dates: Uses current time

## Performance Characteristics

| Operation | Time | Type |
|-----------|------|------|
| Get User | ~150ms | External API |
| Get Posts | ~150ms | External API |
| Get Comments | ~150ms | External API |
| Filter Comments | ~10ms | CPU |
| Calculate Scores | ~20ms | CPU |
| Build Result | ~20ms | Memory |
| **Total** | **~500ms** | **Mixed** |

## Integration Points

### Used By
- **OrderService** (Phase 3: User Analytics)
- **OrderValidationService** (Trust verification)

### External Dependencies
- **Mock Server**
  - GET /users/{id}
  - GET /posts?userId={id}
  - GET /comments

## Scoring Examples

### New User Example
```
Account: 15 days old
Posts: 0
Comments: 2
Role: user

Engagement Score: 6.0 (2 comments × 3)
Trust Score: 61.5
  50 (base) + 1.5 (age) + 1.2 (engagement) + 0 (role) + 5 (some activity)
User Tier: SILVER
Order Limit: ~1,830,000 VND
```

### Active User Example
```
Account: 250 days old
Posts: 12
Comments: 45
Views: 2,500
Role: premium

Engagement Score: 100.0 (capped)
Trust Score: 100.0 (capped)
User Tier: PLATINUM
Order Limit: ~51,000,000 VND
```

### Admin User Example
```
Account: 500 days old
Posts: 3
Comments: 1
Role: admin

Engagement Score: 33.0
Trust Score: 100.0 (admin bonus)
User Tier: PLATINUM (admin role)
Order Limit: ~150,000,000 VND
```

## Related Flows

- [Order Placement Flow](order-placement-flow.md) - Uses analytics in Phase 3
- [Pricing Calculation Flow](pricing-calculation-flow.md) - Role-based discounts

## Monitoring & Logging

### Key Logs
```
Analyzing user: 1
User Analysis - Tier: PLATINUM, Trust Score: 95.0, Engagement Score: 87.5
```

### Metrics to Track
- Average engagement scores
- Trust score distribution
- Tier distribution
- Order limit ranges
- API response times

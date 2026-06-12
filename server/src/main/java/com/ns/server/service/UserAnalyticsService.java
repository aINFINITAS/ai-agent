package com.ns.server.service;

import com.ns.server.client.MockServerClient;
import com.ns.server.dto.CommentDTO;
import com.ns.server.dto.PostDTO;
import com.ns.server.dto.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for analyzing user behavior and engagement
 * Provides insights into user activity for order processing decisions
 */
@Service
public class UserAnalyticsService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserAnalyticsService.class);
    
    private final MockServerClient mockServerClient;
    
    public UserAnalyticsService(MockServerClient mockServerClient) {
        this.mockServerClient = mockServerClient;
    }
    
    /**
     * Perform comprehensive user analysis
     */
    public UserAnalysisResult analyzeUser(Long userId) {
        logger.info("Analyzing user: {}", userId);
        
        UserDTO user = mockServerClient.getUser(userId);
        if (user == null) {
            return null;
        }
        
        // Get user activity data
        List<PostDTO> userPosts = mockServerClient.getPostsByUserId(userId);
        List<CommentDTO> allComments = mockServerClient.getAllComments();
        
        // Filter comments by this user
        List<CommentDTO> userComments = allComments.stream()
            .filter(c -> c.getUserId().equals(userId))
            .toList();
        
        // Calculate metrics
        int totalPosts = userPosts.size();
        int totalComments = userComments.size();
        int totalEngagement = totalPosts + totalComments;
        
        // Calculate engagement score
        double engagementScore = calculateEngagementScore(userPosts, userComments);
        
        // Calculate trust score
        double trustScore = calculateTrustScore(user, totalPosts, totalComments, engagementScore);
        
        // Calculate user tier
        String userTier = determineUserTier(user, engagementScore, trustScore);
        
        // Check user age (account age)
        long accountAgeDays = calculateAccountAge(user.getCreatedAt());
        
        // Calculate activity frequency
        double activityFrequency = calculateActivityFrequency(userPosts, userComments);
        
        return UserAnalysisResult.builder()
            .userId(userId)
            .userName(user.getName())
            .userEmail(user.getEmail())
            .userRole(user.getRole())
            .accountAgeDays(accountAgeDays)
            .totalPosts(totalPosts)
            .totalComments(totalComments)
            .totalEngagement(totalEngagement)
            .engagementScore(engagementScore)
            .trustScore(trustScore)
            .userTier(userTier)
            .activityFrequency(activityFrequency)
            .isActiveUser(totalEngagement > 0)
            .isNewUser(accountAgeDays < 30)
            .isVipUser("admin".equalsIgnoreCase(user.getRole()))
            .build();
    }
    
    /**
     * Calculate engagement score based on user activity
     */
    private double calculateEngagementScore(List<PostDTO> posts, List<CommentDTO> comments) {
        double score = 0.0;
        
        // Posts are worth more than comments
        score += posts.size() * 10.0;
        score += comments.size() * 3.0;
        
        // Bonus for post views
        int totalViews = posts.stream()
            .mapToInt(p -> p.getViews() != null ? p.getViews() : 0)
            .sum();
        score += totalViews * 0.1;
        
        // Bonus for recent activity
        long recentPosts = posts.stream()
            .filter(p -> p.getCreatedAt() != null)
            .filter(p -> ChronoUnit.DAYS.between(p.getCreatedAt(), Instant.now()) < 30)
            .count();
        score += recentPosts * 5.0;
        
        // Normalize to 0-100 scale
        return Math.min(100.0, score);
    }
    
    /**
     * Calculate trust score for user
     */
    private double calculateTrustScore(UserDTO user, int totalPosts, int totalComments, 
                                      double engagementScore) {
        double trustScore = 50.0; // Base trust score
        
        // Account age bonus (max 20 points)
        long accountAgeDays = calculateAccountAge(user.getCreatedAt());
        trustScore += Math.min(20.0, accountAgeDays * 0.1);
        
        // Engagement bonus (max 20 points)
        trustScore += Math.min(20.0, engagementScore * 0.2);
        
        // Role bonus
        if ("admin".equalsIgnoreCase(user.getRole())) {
            trustScore += 20.0;
        } else if ("premium".equalsIgnoreCase(user.getRole())) {
            trustScore += 10.0;
        }
        
        // Activity consistency bonus (max 10 points)
        if (totalPosts > 0 && totalComments > 0) {
            trustScore += 10.0;
        } else if (totalPosts > 0 || totalComments > 0) {
            trustScore += 5.0;
        }
        
        return Math.min(100.0, trustScore);
    }
    
    /**
     * Determine user tier based on metrics
     */
    private String determineUserTier(UserDTO user, double engagementScore, double trustScore) {
        if ("admin".equalsIgnoreCase(user.getRole())) {
            return "PLATINUM";
        }
        
        double combinedScore = (engagementScore + trustScore) / 2;
        
        if (combinedScore >= 80) {
            return "GOLD";
        } else if (combinedScore >= 60) {
            return "SILVER";
        } else if (combinedScore >= 40) {
            return "BRONZE";
        } else {
            return "STANDARD";
        }
    }
    
    /**
     * Calculate account age in days
     */
    private long calculateAccountAge(Instant createdAt) {
        if (createdAt == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(createdAt, Instant.now());
    }
    
    /**
     * Calculate activity frequency (activities per day)
     */
    private double calculateActivityFrequency(List<PostDTO> posts, List<CommentDTO> comments) {
        int totalActivities = posts.size() + comments.size();
        if (totalActivities == 0) {
            return 0.0;
        }
        
        // Find earliest activity date
        Instant earliestDate = Instant.now();
        
        for (PostDTO post : posts) {
            if (post.getCreatedAt() != null && post.getCreatedAt().isBefore(earliestDate)) {
                earliestDate = post.getCreatedAt();
            }
        }
        
        for (CommentDTO comment : comments) {
            if (comment.getCreatedAt() != null && comment.getCreatedAt().isBefore(earliestDate)) {
                earliestDate = comment.getCreatedAt();
            }
        }
        
        long daysSinceFirstActivity = ChronoUnit.DAYS.between(earliestDate, Instant.now());
        if (daysSinceFirstActivity == 0) {
            daysSinceFirstActivity = 1;
        }
        
        return (double) totalActivities / daysSinceFirstActivity;
    }
    
    /**
     * Check if user is eligible for special promotions
     */
    public boolean isEligibleForPromotion(UserAnalysisResult analysis) {
        if (analysis == null) {
            return false;
        }
        
        // VIP users always eligible
        if (analysis.isVipUser()) {
            return true;
        }
        
        // New users eligible for welcome promotion
        if (analysis.isNewUser()) {
            return true;
        }
        
        // Active users with good trust score
        if (analysis.isActiveUser() && analysis.getTrustScore() >= 70.0) {
            return true;
        }
        
        // Gold and Platinum tiers
        if ("GOLD".equals(analysis.getUserTier()) || "PLATINUM".equals(analysis.getUserTier())) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Get recommended order limit for user
     */
    public double getRecommendedOrderLimit(UserAnalysisResult analysis) {
        if (analysis == null) {
            return 1000000.0; // Default 1M VND
        }
        
        double baseLimit = 1000000.0;
        
        // Adjust based on trust score
        double trustMultiplier = analysis.getTrustScore() / 50.0; // 1.0 to 2.0
        baseLimit *= trustMultiplier;
        
        // Adjust based on account age
        if (analysis.getAccountAgeDays() > 365) {
            baseLimit *= 5.0;
        } else if (analysis.getAccountAgeDays() > 180) {
            baseLimit *= 3.0;
        } else if (analysis.getAccountAgeDays() > 90) {
            baseLimit *= 2.0;
        }
        
        // Tier bonuses
        switch (analysis.getUserTier()) {
            case "PLATINUM":
                baseLimit *= 10.0;
                break;
            case "GOLD":
                baseLimit *= 5.0;
                break;
            case "SILVER":
                baseLimit *= 2.5;
                break;
            case "BRONZE":
                baseLimit *= 1.5;
                break;
        }
        
        return baseLimit;
    }
    
    /**
     * User analysis result data structure
     */
    public static class UserAnalysisResult {
        private Long userId;
        private String userName;
        private String userEmail;
        private String userRole;
        private long accountAgeDays;
        private int totalPosts;
        private int totalComments;
        private int totalEngagement;
        private double engagementScore;
        private double trustScore;
        private String userTier;
        private double activityFrequency;
        private boolean isActiveUser;
        private boolean isNewUser;
        private boolean isVipUser;
        
        public static UserAnalysisResultBuilder builder() {
            return new UserAnalysisResultBuilder();
        }
        
        // Getters
        public Long getUserId() { return userId; }
        public String getUserName() { return userName; }
        public String getUserEmail() { return userEmail; }
        public String getUserRole() { return userRole; }
        public long getAccountAgeDays() { return accountAgeDays; }
        public int getTotalPosts() { return totalPosts; }
        public int getTotalComments() { return totalComments; }
        public int getTotalEngagement() { return totalEngagement; }
        public double getEngagementScore() { return engagementScore; }
        public double getTrustScore() { return trustScore; }
        public String getUserTier() { return userTier; }
        public double getActivityFrequency() { return activityFrequency; }
        public boolean isActiveUser() { return isActiveUser; }
        public boolean isNewUser() { return isNewUser; }
        public boolean isVipUser() { return isVipUser; }
        
        public static class UserAnalysisResultBuilder {
            private Long userId;
            private String userName;
            private String userEmail;
            private String userRole;
            private long accountAgeDays;
            private int totalPosts;
            private int totalComments;
            private int totalEngagement;
            private double engagementScore;
            private double trustScore;
            private String userTier;
            private double activityFrequency;
            private boolean isActiveUser;
            private boolean isNewUser;
            private boolean isVipUser;
            
            public UserAnalysisResultBuilder userId(Long userId) {
                this.userId = userId;
                return this;
            }
            
            public UserAnalysisResultBuilder userName(String userName) {
                this.userName = userName;
                return this;
            }
            
            public UserAnalysisResultBuilder userEmail(String userEmail) {
                this.userEmail = userEmail;
                return this;
            }
            
            public UserAnalysisResultBuilder userRole(String userRole) {
                this.userRole = userRole;
                return this;
            }
            
            public UserAnalysisResultBuilder accountAgeDays(long accountAgeDays) {
                this.accountAgeDays = accountAgeDays;
                return this;
            }
            
            public UserAnalysisResultBuilder totalPosts(int totalPosts) {
                this.totalPosts = totalPosts;
                return this;
            }
            
            public UserAnalysisResultBuilder totalComments(int totalComments) {
                this.totalComments = totalComments;
                return this;
            }
            
            public UserAnalysisResultBuilder totalEngagement(int totalEngagement) {
                this.totalEngagement = totalEngagement;
                return this;
            }
            
            public UserAnalysisResultBuilder engagementScore(double engagementScore) {
                this.engagementScore = engagementScore;
                return this;
            }
            
            public UserAnalysisResultBuilder trustScore(double trustScore) {
                this.trustScore = trustScore;
                return this;
            }
            
            public UserAnalysisResultBuilder userTier(String userTier) {
                this.userTier = userTier;
                return this;
            }
            
            public UserAnalysisResultBuilder activityFrequency(double activityFrequency) {
                this.activityFrequency = activityFrequency;
                return this;
            }
            
            public UserAnalysisResultBuilder isActiveUser(boolean isActiveUser) {
                this.isActiveUser = isActiveUser;
                return this;
            }
            
            public UserAnalysisResultBuilder isNewUser(boolean isNewUser) {
                this.isNewUser = isNewUser;
                return this;
            }
            
            public UserAnalysisResultBuilder isVipUser(boolean isVipUser) {
                this.isVipUser = isVipUser;
                return this;
            }
            
            public UserAnalysisResult build() {
                UserAnalysisResult result = new UserAnalysisResult();
                result.userId = this.userId;
                result.userName = this.userName;
                result.userEmail = this.userEmail;
                result.userRole = this.userRole;
                result.accountAgeDays = this.accountAgeDays;
                result.totalPosts = this.totalPosts;
                result.totalComments = this.totalComments;
                result.totalEngagement = this.totalEngagement;
                result.engagementScore = this.engagementScore;
                result.trustScore = this.trustScore;
                result.userTier = this.userTier;
                result.activityFrequency = this.activityFrequency;
                result.isActiveUser = this.isActiveUser;
                result.isNewUser = this.isNewUser;
                result.isVipUser = this.isVipUser;
                return result;
            }
        }
    }
}

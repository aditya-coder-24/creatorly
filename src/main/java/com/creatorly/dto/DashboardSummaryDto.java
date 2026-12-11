package com.creatorly.dto;

import java.util.List;

public class DashboardSummaryDto {
    private CreatorProfileResponse currentUser;
    private int profileViews;
    private long requestsSent;
    private long requestsReceived;
    private long successfulCollaborations;
    private long connectionsCount;
    private long unreadNotifications;
    private long unreadMessages;
    private List<CreatorProfileResponse> featuredCreators;
    private List<CreatorProfileResponse> recommendedCreators;
    private List<NotificationResponseDto> recentActivity;
    private List<FeedPostDto> feedPosts;

    public CreatorProfileResponse getCurrentUser() { return currentUser; }
    public void setCurrentUser(CreatorProfileResponse currentUser) { this.currentUser = currentUser; }
    public int getProfileViews() { return profileViews; }
    public void setProfileViews(int profileViews) { this.profileViews = profileViews; }
    public long getRequestsSent() { return requestsSent; }
    public void setRequestsSent(long requestsSent) { this.requestsSent = requestsSent; }
    public long getRequestsReceived() { return requestsReceived; }
    public void setRequestsReceived(long requestsReceived) { this.requestsReceived = requestsReceived; }
    public long getSuccessfulCollaborations() { return successfulCollaborations; }
    public void setSuccessfulCollaborations(long successfulCollaborations) { this.successfulCollaborations = successfulCollaborations; }
    public long getConnectionsCount() { return connectionsCount; }
    public void setConnectionsCount(long connectionsCount) { this.connectionsCount = connectionsCount; }
    public long getUnreadNotifications() { return unreadNotifications; }
    public void setUnreadNotifications(long unreadNotifications) { this.unreadNotifications = unreadNotifications; }
    public long getUnreadMessages() { return unreadMessages; }
    public void setUnreadMessages(long unreadMessages) { this.unreadMessages = unreadMessages; }
    public List<CreatorProfileResponse> getFeaturedCreators() { return featuredCreators; }
    public void setFeaturedCreators(List<CreatorProfileResponse> featuredCreators) { this.featuredCreators = featuredCreators; }
    public List<CreatorProfileResponse> getRecommendedCreators() { return recommendedCreators; }
    public void setRecommendedCreators(List<CreatorProfileResponse> recommendedCreators) { this.recommendedCreators = recommendedCreators; }
    public List<NotificationResponseDto> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<NotificationResponseDto> recentActivity) { this.recentActivity = recentActivity; }
    public List<FeedPostDto> getFeedPosts() { return feedPosts; }
    public void setFeedPosts(List<FeedPostDto> feedPosts) { this.feedPosts = feedPosts; }
}

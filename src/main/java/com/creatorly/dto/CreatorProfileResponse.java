package com.creatorly.dto;

import java.time.LocalDateTime;
import java.util.List;

public class CreatorProfileResponse {
    private Long userId;
    private Long profileId;
    private String fullName;
    private String username;
    private String bio;
    private String profilePicture;
    private String location;
    private String country;
    private String primaryNiche;
    private String secondaryNiche;
    private String instagramUsername;
    private String otherSocialLinks;
    private Integer followerCount;
    private Integer postsCount;
    private Integer followingCount;
    private String contentType;
    private String collaborationPreferences;
    private String preferredCollabLocation;
    private String audienceCategory;
    private String profileVisibility;
    private Integer profileViews;
    private Boolean featured;
    private List<String> interests;
    private MatchScoreResponse matchScore;
    private LocalDateTime joinedAt;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getPrimaryNiche() { return primaryNiche; }
    public void setPrimaryNiche(String primaryNiche) { this.primaryNiche = primaryNiche; }
    public String getSecondaryNiche() { return secondaryNiche; }
    public void setSecondaryNiche(String secondaryNiche) { this.secondaryNiche = secondaryNiche; }
    public String getInstagramUsername() { return instagramUsername; }
    public void setInstagramUsername(String instagramUsername) { this.instagramUsername = instagramUsername; }
    public String getOtherSocialLinks() { return otherSocialLinks; }
    public void setOtherSocialLinks(String otherSocialLinks) { this.otherSocialLinks = otherSocialLinks; }
    public Integer getFollowerCount() { return followerCount; }
    public void setFollowerCount(Integer followerCount) { this.followerCount = followerCount; }
    public Integer getPostsCount() { return postsCount; }
    public void setPostsCount(Integer postsCount) { this.postsCount = postsCount; }
    public Integer getFollowingCount() { return followingCount; }
    public void setFollowingCount(Integer followingCount) { this.followingCount = followingCount; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public String getCollaborationPreferences() { return collaborationPreferences; }
    public void setCollaborationPreferences(String collaborationPreferences) { this.collaborationPreferences = collaborationPreferences; }
    public String getPreferredCollabLocation() { return preferredCollabLocation; }
    public void setPreferredCollabLocation(String preferredCollabLocation) { this.preferredCollabLocation = preferredCollabLocation; }
    public String getAudienceCategory() { return audienceCategory; }
    public void setAudienceCategory(String audienceCategory) { this.audienceCategory = audienceCategory; }
    public String getProfileVisibility() { return profileVisibility; }
    public void setProfileVisibility(String profileVisibility) { this.profileVisibility = profileVisibility; }
    public Integer getProfileViews() { return profileViews; }
    public void setProfileViews(Integer profileViews) { this.profileViews = profileViews; }
    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }
    public MatchScoreResponse getMatchScore() { return matchScore; }
    public void setMatchScore(MatchScoreResponse matchScore) { this.matchScore = matchScore; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }
}

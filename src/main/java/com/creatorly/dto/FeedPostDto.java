package com.creatorly.dto;

import java.time.LocalDateTime;

public class FeedPostDto {
    private Long id;
    private Long creatorUserId;
    private String creatorName;
    private String creatorUsername;
    private String creatorAvatar;
    private String creatorLocation;
    private Integer creatorFollowers;
    private String imageUrl;
    private String caption;
    private String niche;
    private String collabCall;
    private Integer likesCount;
    private Double matchScore;
    private String matchLabel;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCreatorUserId() { return creatorUserId; }
    public void setCreatorUserId(Long creatorUserId) { this.creatorUserId = creatorUserId; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public String getCreatorUsername() { return creatorUsername; }
    public void setCreatorUsername(String creatorUsername) { this.creatorUsername = creatorUsername; }
    public String getCreatorAvatar() { return creatorAvatar; }
    public void setCreatorAvatar(String creatorAvatar) { this.creatorAvatar = creatorAvatar; }
    public String getCreatorLocation() { return creatorLocation; }
    public void setCreatorLocation(String creatorLocation) { this.creatorLocation = creatorLocation; }
    public Integer getCreatorFollowers() { return creatorFollowers; }
    public void setCreatorFollowers(Integer creatorFollowers) { this.creatorFollowers = creatorFollowers; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
    public String getNiche() { return niche; }
    public void setNiche(String niche) { this.niche = niche; }
    public String getCollabCall() { return collabCall; }
    public void setCollabCall(String collabCall) { this.collabCall = collabCall; }
    public Integer getLikesCount() { return likesCount; }
    public void setLikesCount(Integer likesCount) { this.likesCount = likesCount; }
    public Double getMatchScore() { return matchScore; }
    public void setMatchScore(Double matchScore) { this.matchScore = matchScore; }
    public String getMatchLabel() { return matchLabel; }
    public void setMatchLabel(String matchLabel) { this.matchLabel = matchLabel; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

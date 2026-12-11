package com.creatorly.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public class CreatorProfileRequest {
    private String fullName;

    @Size(max = 600, message = "Bio cannot exceed 600 characters")
    private String bio;

    private String profilePicture;

    @NotBlank(message = "Location (city) is required")
    private String location;

    private String country = "India";

    @NotBlank(message = "Primary niche is required")
    private String primaryNiche;

    private String secondaryNiche;
    private String instagramUsername;
    private String otherSocialLinks;

    @Min(value = 0, message = "Follower count cannot be negative")
    private Integer followerCount = 0;

    @NotBlank(message = "Content type is required")
    private String contentType;

    private String collaborationPreferences;
    private String preferredCollabLocation;
    private String audienceCategory;
    private String profileVisibility = "PUBLIC";
    private List<String> interests;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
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
    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }
}

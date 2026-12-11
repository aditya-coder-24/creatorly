package com.creatorly.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "creator_profiles", indexes = {
    @Index(name = "idx_cp_primary_niche", columnList = "primary_niche"),
    @Index(name = "idx_cp_location", columnList = "location"),
    @Index(name = "idx_cp_followers", columnList = "follower_count")
})
public class CreatorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "bio", length = 600)
    private String bio;

    @Column(name = "profile_picture", length = 500)
    private String profilePicture;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "country", length = 80)
    private String country = "India";

    @Column(name = "primary_niche", length = 80)
    private String primaryNiche;

    @Column(name = "secondary_niche", length = 80)
    private String secondaryNiche;

    @Column(name = "instagram_username", length = 100)
    private String instagramUsername;

    @Column(name = "other_social_links", length = 500)
    private String otherSocialLinks;

    @Column(name = "follower_count")
    private Integer followerCount = 0;

    @Column(name = "posts_count")
    private Integer postsCount = 0;

    @Column(name = "following_count")
    private Integer followingCount = 0;

    @Column(name = "content_type", length = 120)
    private String contentType;

    @Column(name = "collaboration_preferences", length = 500)
    private String collaborationPreferences;

    @Column(name = "preferred_collab_location", length = 100)
    private String preferredCollabLocation;

    @Column(name = "audience_category", length = 80)
    private String audienceCategory;

    @Column(name = "profile_visibility", length = 20)
    private String profileVisibility = "PUBLIC";

    @Column(name = "profile_views")
    private Integer profileViews = 0;

    @Column(name = "featured")
    private Boolean featured = false;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }

    public CreatorProfile() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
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
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

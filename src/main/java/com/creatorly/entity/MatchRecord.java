package com.creatorly.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches", uniqueConstraints = {
    @UniqueConstraint(name = "uk_match_pair", columnNames = {"creator_one_id", "creator_two_id"})
})
public class MatchRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_one_id", nullable = false)
    private User creatorOne;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_two_id", nullable = false)
    private User creatorTwo;

    @Column(name = "niche_score", nullable = false)
    private Double nicheScore;

    @Column(name = "audience_score", nullable = false)
    private Double audienceScore;

    @Column(name = "location_score", nullable = false)
    private Double locationScore;

    @Column(name = "interest_score", nullable = false)
    private Double interestScore;

    @Column(name = "overall_score", nullable = false)
    private Double overallScore;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    @PrePersist
    @PreUpdate
    protected void onCalc() {
        this.calculatedAt = LocalDateTime.now();
    }

    public MatchRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getCreatorOne() { return creatorOne; }
    public void setCreatorOne(User creatorOne) { this.creatorOne = creatorOne; }
    public User getCreatorTwo() { return creatorTwo; }
    public void setCreatorTwo(User creatorTwo) { this.creatorTwo = creatorTwo; }
    public Double getNicheScore() { return nicheScore; }
    public void setNicheScore(Double nicheScore) { this.nicheScore = nicheScore; }
    public Double getAudienceScore() { return audienceScore; }
    public void setAudienceScore(Double audienceScore) { this.audienceScore = audienceScore; }
    public Double getLocationScore() { return locationScore; }
    public void setLocationScore(Double locationScore) { this.locationScore = locationScore; }
    public Double getInterestScore() { return interestScore; }
    public void setInterestScore(Double interestScore) { this.interestScore = interestScore; }
    public Double getOverallScore() { return overallScore; }
    public void setOverallScore(Double overallScore) { this.overallScore = overallScore; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
}

package com.creatorly.dto;

import java.util.List;

public class MatchScoreResponse {
    private Long targetUserId;
    private double nicheScore;
    private double audienceScore;
    private double locationScore;
    private double interestScore;
    private double overallScore;
    private String matchLabel;
    private List<String> explanations;

    public MatchScoreResponse() {}

    public Long getTargetUserId() { return targetUserId; }
    public void setTargetUserId(Long targetUserId) { this.targetUserId = targetUserId; }
    public double getNicheScore() { return nicheScore; }
    public void setNicheScore(double nicheScore) { this.nicheScore = nicheScore; }
    public double getAudienceScore() { return audienceScore; }
    public void setAudienceScore(double audienceScore) { this.audienceScore = audienceScore; }
    public double getLocationScore() { return locationScore; }
    public void setLocationScore(double locationScore) { this.locationScore = locationScore; }
    public double getInterestScore() { return interestScore; }
    public void setInterestScore(double interestScore) { this.interestScore = interestScore; }
    public double getOverallScore() { return overallScore; }
    public void setOverallScore(double overallScore) { this.overallScore = overallScore; }
    public String getMatchLabel() { return matchLabel; }
    public void setMatchLabel(String matchLabel) { this.matchLabel = matchLabel; }
    public List<String> getExplanations() { return explanations; }
    public void setExplanations(List<String> explanations) { this.explanations = explanations; }
}

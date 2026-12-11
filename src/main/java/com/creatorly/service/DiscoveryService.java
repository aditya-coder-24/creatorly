package com.creatorly.service;

import com.creatorly.dto.CreatorProfileResponse;
import com.creatorly.dto.MatchScoreResponse;
import com.creatorly.entity.CreatorProfile;
import com.creatorly.exception.ResourceNotFoundException;
import com.creatorly.repository.CreatorProfileRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DiscoveryService {

    private final CreatorProfileRepository profileRepository;
    private final MatchingService matchingService;
    private final CreatorProfileService profileService;

    public DiscoveryService(CreatorProfileRepository profileRepository,
                            MatchingService matchingService,
                            CreatorProfileService profileService) {
        this.profileRepository = profileRepository;
        this.matchingService = matchingService;
        this.profileService = profileService;
    }

    public List<CreatorProfileResponse> searchCreators(
            Long currentUserId,
            String query,
            String niche,
            String location,
            Integer minFollowers,
            Integer maxFollowers,
            String contentType,
            String collabPref,
            String audienceCategory,
            String sortBy) {

        Optional<CreatorProfile> viewerOpt = profileRepository.findByUserId(currentUserId);
        List<CreatorProfile> candidates = profileRepository.findByUserIdNotAndProfileVisibility(currentUserId, "PUBLIC");

        String q = norm(query);
        String n = norm(niche);
        String loc = norm(location);
        String ct = norm(contentType);
        String cp = norm(collabPref);
        String ac = norm(audienceCategory);

        List<CreatorProfileResponse> filtered = candidates.stream()
                .filter(p -> {
                    if (!q.isEmpty()) {
                        boolean matchName = norm(p.getUser().getFullName()).contains(q);
                        boolean matchUser = norm(p.getUser().getUsername()).contains(q);
                        boolean matchNiche = norm(p.getPrimaryNiche()).contains(q) || norm(p.getSecondaryNiche()).contains(q);
                        boolean matchLoc = norm(p.getLocation()).contains(q);
                        boolean matchBio = norm(p.getBio()).contains(q);
                        if (!(matchName || matchUser || matchNiche || matchLoc || matchBio)) return false;
                    }
                    if (!n.isEmpty() && !norm(p.getPrimaryNiche()).equals(n) && !norm(p.getSecondaryNiche()).equals(n)) return false;
                    if (!loc.isEmpty() && !norm(p.getLocation()).contains(loc)) return false;
                    int followers = p.getFollowerCount() != null ? p.getFollowerCount() : 0;
                    if (minFollowers != null && followers < minFollowers) return false;
                    if (maxFollowers != null && followers > maxFollowers) return false;
                    if (!ct.isEmpty() && !norm(p.getContentType()).contains(ct)) return false;
                    if (!cp.isEmpty() && !norm(p.getCollaborationPreferences()).contains(cp)) return false;
                    if (!ac.isEmpty() && !norm(p.getAudienceCategory()).equals(ac)) return false;
                    return true;
                })
                .map(p -> {
                    MatchScoreResponse score = viewerOpt.map(v -> matchingService.calculateAndPersistMatch(v, p)).orElse(null);
                    return profileService.toDto(p, score);
                })
                .collect(Collectors.toList());

        String sort = norm(sortBy);
        switch (sort) {
            case "most_followers" -> filtered.sort(Comparator.comparingInt((CreatorProfileResponse c) -> c.getFollowerCount() != null ? c.getFollowerCount() : 0).reversed());
            case "least_followers" -> filtered.sort(Comparator.comparingInt(c -> c.getFollowerCount() != null ? c.getFollowerCount() : 0));
            case "recently_joined" -> filtered.sort(Comparator.comparing(CreatorProfileResponse::getJoinedAt, Comparator.nullsLast(Comparator.reverseOrder())));
            default -> filtered.sort(Comparator.comparingDouble((CreatorProfileResponse c) -> c.getMatchScore() != null ? c.getMatchScore().getOverallScore() : 0.0).reversed());
        }
        return filtered;
    }

    public List<CreatorProfileResponse> getRecommendations(Long currentUserId) {
        return searchCreators(currentUserId, null, null, null, null, null, null, null, null, "highest_match");
    }

    public MatchScoreResponse getMatchScore(Long currentUserId, Long targetUserId) {
        CreatorProfile source = profileRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Please complete your creator profile first."));
        CreatorProfile target = profileRepository.findByUserId(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Target creator profile not found."));
        return matchingService.calculateAndPersistMatch(source, target);
    }

    private String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}

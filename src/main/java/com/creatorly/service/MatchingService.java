package com.creatorly.service;

import com.creatorly.dto.MatchScoreResponse;
import com.creatorly.entity.CreatorProfile;
import com.creatorly.entity.MatchRecord;
import com.creatorly.entity.UserInterest;
import com.creatorly.repository.MatchRecordRepository;
import com.creatorly.repository.UserInterestRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Intelligent Creator Matching Service.
 * Formula: M = (wN * N) + (wA * A) + (wL * L) + (wC * C)
 * Default weights: Niche 35%, Audience 25%, Location 20%, Collaboration Interests 20%.
 */
@Service
public class MatchingService {

    private final UserInterestRepository userInterestRepository;
    private final MatchRecordRepository matchRecordRepository;

    @Value("${creatorly.matching.weight.niche:0.35}")
    private double nicheWeight = 0.35;

    @Value("${creatorly.matching.weight.audience:0.25}")
    private double audienceWeight = 0.25;

    @Value("${creatorly.matching.weight.location:0.20}")
    private double locationWeight = 0.20;

    @Value("${creatorly.matching.weight.interest:0.20}")
    private double interestWeight = 0.20;

    private static final Map<String, Set<String>> RELATED_NICHES = new HashMap<>();
    private static final Map<String, String> CITY_TO_STATE = new HashMap<>();

    static {
        RELATED_NICHES.put("fashion", Set.of("beauty", "lifestyle", "photography", "art and design"));
        RELATED_NICHES.put("beauty", Set.of("fashion", "lifestyle", "photography"));
        RELATED_NICHES.put("lifestyle", Set.of("fashion", "travel", "food", "fitness", "beauty", "entertainment"));
        RELATED_NICHES.put("travel", Set.of("photography", "lifestyle", "food", "entertainment"));
        RELATED_NICHES.put("fitness", Set.of("lifestyle", "food", "education"));
        RELATED_NICHES.put("food", Set.of("lifestyle", "travel", "fitness", "photography"));
        RELATED_NICHES.put("photography", Set.of("travel", "fashion", "art and design", "lifestyle", "food"));
        RELATED_NICHES.put("gaming", Set.of("technology", "entertainment", "music"));
        RELATED_NICHES.put("technology", Set.of("gaming", "education", "business"));
        RELATED_NICHES.put("education", Set.of("technology", "business", "fitness"));
        RELATED_NICHES.put("entertainment", Set.of("music", "gaming", "lifestyle", "travel"));
        RELATED_NICHES.put("business", Set.of("technology", "education", "lifestyle"));
        RELATED_NICHES.put("art and design", Set.of("photography", "fashion", "music", "entertainment"));
        RELATED_NICHES.put("music", Set.of("entertainment", "art and design", "gaming"));

        CITY_TO_STATE.put("mumbai", "maharashtra");
        CITY_TO_STATE.put("pune", "maharashtra");
        CITY_TO_STATE.put("nagpur", "maharashtra");
        CITY_TO_STATE.put("delhi", "delhi");
        CITY_TO_STATE.put("new delhi", "delhi");
        CITY_TO_STATE.put("noida", "uttar pradesh");
        CITY_TO_STATE.put("lucknow", "uttar pradesh");
        CITY_TO_STATE.put("gurugram", "haryana");
        CITY_TO_STATE.put("gurgaon", "haryana");
        CITY_TO_STATE.put("bengaluru", "karnataka");
        CITY_TO_STATE.put("bangalore", "karnataka");
        CITY_TO_STATE.put("mysuru", "karnataka");
        CITY_TO_STATE.put("hyderabad", "telangana");
        CITY_TO_STATE.put("chennai", "tamil nadu");
        CITY_TO_STATE.put("coimbatore", "tamil nadu");
        CITY_TO_STATE.put("kolkata", "west bengal");
        CITY_TO_STATE.put("jaipur", "rajasthan");
        CITY_TO_STATE.put("udaipur", "rajasthan");
        CITY_TO_STATE.put("indore", "madhya pradesh");
        CITY_TO_STATE.put("bhopal", "madhya pradesh");
        CITY_TO_STATE.put("mhow", "madhya pradesh");
        CITY_TO_STATE.put("ahmedabad", "gujarat");
        CITY_TO_STATE.put("surat", "gujarat");
        CITY_TO_STATE.put("kochi", "kerala");
        CITY_TO_STATE.put("goa", "goa");
        CITY_TO_STATE.put("panaji", "goa");
        CITY_TO_STATE.put("chandigarh", "chandigarh");
        CITY_TO_STATE.put("raipur", "chhattisgarh");
    }

    public MatchingService(UserInterestRepository userInterestRepository,
                           MatchRecordRepository matchRecordRepository) {
        this.userInterestRepository = userInterestRepository;
        this.matchRecordRepository = matchRecordRepository;
    }

    public void setWeights(double niche, double audience, double location, double interest) {
        this.nicheWeight = niche;
        this.audienceWeight = audience;
        this.locationWeight = location;
        this.interestWeight = interest;
    }

    @Transactional
    public MatchScoreResponse calculateAndPersistMatch(CreatorProfile source, CreatorProfile target) {
        List<String> sourceInterests = extractInterests(source);
        List<String> targetInterests = extractInterests(target);
        MatchScoreResponse response = calculateMatch(source, target, sourceInterests, targetInterests);

        if (source.getUser() != null && target.getUser() != null
                && source.getUser().getId() != null && target.getUser().getId() != null) {
            MatchRecord record = matchRecordRepository
                    .findByCreatorOneIdAndCreatorTwoId(source.getUser().getId(), target.getUser().getId())
                    .orElseGet(MatchRecord::new);
            record.setCreatorOne(source.getUser());
            record.setCreatorTwo(target.getUser());
            record.setNicheScore(response.getNicheScore());
            record.setAudienceScore(response.getAudienceScore());
            record.setLocationScore(response.getLocationScore());
            record.setInterestScore(response.getInterestScore());
            record.setOverallScore(response.getOverallScore());
            matchRecordRepository.save(record);
        }
        return response;
    }

    public MatchScoreResponse calculateMatch(CreatorProfile source, CreatorProfile target,
                                             List<String> sourceInterests, List<String> targetInterests) {
        double nScore = calculateNicheScore(source, target);
        double aScore = calculateAudienceScore(source.getFollowerCount(), target.getFollowerCount());
        double lScore = calculateLocationScore(source.getLocation(), target.getLocation());
        double cScore = calculateInterestScore(sourceInterests, targetInterests);

        double overall = round1((nicheWeight * nScore) + (audienceWeight * aScore)
                + (locationWeight * lScore) + (interestWeight * cScore));

        MatchScoreResponse res = new MatchScoreResponse();
        if (target.getUser() != null) {
            res.setTargetUserId(target.getUser().getId());
        }
        res.setNicheScore(round1(nScore));
        res.setAudienceScore(round1(aScore));
        res.setLocationScore(round1(lScore));
        res.setInterestScore(round1(cScore));
        res.setOverallScore(overall);
        res.setMatchLabel(resolveMatchLabel(overall));
        res.setExplanations(buildExplanations(source, target, nScore, aScore, lScore, cScore));
        return res;
    }

    public double calculateNicheScore(CreatorProfile a, CreatorProfile b) {
        String pA = normalize(a.getPrimaryNiche());
        String pB = normalize(b.getPrimaryNiche());
        if (pA.isEmpty() || pB.isEmpty()) return 40.0;
        if (pA.equals(pB)) return 100.0;

        String sA = normalize(a.getSecondaryNiche());
        String sB = normalize(b.getSecondaryNiche());
        if (!sA.isEmpty() && sA.equals(pB)) return 85.0;
        if (!sB.isEmpty() && sB.equals(pA)) return 85.0;

        if (RELATED_NICHES.getOrDefault(pA, Collections.emptySet()).contains(pB)) {
            return 75.0;
        }
        if (!sA.isEmpty() && !sB.isEmpty() && sA.equals(sB)) {
            return 65.0;
        }
        return 25.0;
    }

    public double calculateAudienceScore(Integer followersA, Integer followersB) {
        int fA = (followersA == null || followersA < 0) ? 0 : followersA;
        int fB = (followersB == null || followersB < 0) ? 0 : followersB;

        if (fA == 0 && fB == 0) return 100.0;
        int max = Math.max(fA, fB);
        int min = Math.min(fA, fB);
        if (max == 0) return 50.0;

        // Ratio-based similarity with smooth floor so micro-creators can still match meaningfully
        double ratio = (double) min / (double) max;
        double score = 20.0 + (80.0 * Math.pow(ratio, 0.55));
        return Math.min(100.0, Math.max(0.0, score));
    }

    public double calculateLocationScore(String locA, String locB) {
        String cityA = normalize(locA);
        String cityB = normalize(locB);
        if (cityA.isEmpty() || cityB.isEmpty()) return 40.0;
        if (cityA.equals(cityB)) return 100.0;

        String stateA = CITY_TO_STATE.getOrDefault(cityA, "");
        String stateB = CITY_TO_STATE.getOrDefault(cityB, "");
        if (!stateA.isEmpty() && stateA.equals(stateB)) {
            return 70.0;
        }
        return 30.0;
    }

    public double calculateInterestScore(List<String> listA, List<String> listB) {
        Set<String> setA = toNormalizedSet(listA);
        Set<String> setB = toNormalizedSet(listB);

        if (setA.isEmpty() || setB.isEmpty()) return 35.0;

        Set<String> intersection = new HashSet<>(setA);
        intersection.retainAll(setB);

        Set<String> union = new HashSet<>(setA);
        union.addAll(setB);
        if (union.isEmpty()) return 35.0;

        double jaccard = (double) intersection.size() / (double) union.size();
        // Scale so 1+ shared interests yields strong positive signal
        double score = 20.0 + (80.0 * Math.min(1.0, jaccard * 1.4));
        return Math.min(100.0, Math.max(0.0, score));
    }

    public String resolveMatchLabel(double overallScore) {
        if (overallScore >= 90.0) return "Excellent Match";
        if (overallScore >= 75.0) return "Strong Match";
        if (overallScore >= 60.0) return "Good Match";
        return "Low Compatibility";
    }

    private List<String> buildExplanations(CreatorProfile source, CreatorProfile target,
                                           double nScore, double aScore, double lScore, double cScore) {
        List<String> list = new ArrayList<>();
        if (nScore >= 100) {
            list.add("Same content niche (" + target.getPrimaryNiche() + ")");
        } else if (nScore >= 75) {
            list.add("Closely related content niche (" + target.getPrimaryNiche() + ")");
        }
        if (aScore >= 75) {
            list.add("Similar audience size");
        }
        if (lScore >= 100) {
            list.add("Same city (" + target.getLocation() + ")");
        } else if (lScore >= 70) {
            list.add("Same region/state");
        }
        if (cScore >= 60) {
            list.add("Shared collaboration interests");
        }
        if (list.isEmpty()) {
            list.add("Cross-niche creative opportunity");
        }
        return list;
    }

    private List<String> extractInterests(CreatorProfile profile) {
        List<String> combined = new ArrayList<>();
        if (profile.getUser() != null && profile.getUser().getId() != null) {
            List<UserInterest> dbInterests = userInterestRepository.findByUserId(profile.getUser().getId());
            dbInterests.forEach(ui -> combined.add(ui.getInterestName()));
        }
        if (profile.getCollaborationPreferences() != null && !profile.getCollaborationPreferences().isBlank()) {
            Arrays.stream(profile.getCollaborationPreferences().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(combined::add);
        }
        return combined;
    }

    private Set<String> toNormalizedSet(List<String> items) {
        if (items == null) return Collections.emptySet();
        return items.stream()
                .filter(Objects::nonNull)
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    private String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}

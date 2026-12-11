package com.creatorly.service;

import com.creatorly.dto.MatchScoreResponse;
import com.creatorly.entity.CreatorProfile;
import com.creatorly.entity.User;
import com.creatorly.repository.MatchRecordRepository;
import com.creatorly.repository.UserInterestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchingServiceTest {

    private MatchingService matchingService;

    @BeforeEach
    void setUp() {
        UserInterestRepository interestRepo = Mockito.mock(UserInterestRepository.class);
        MatchRecordRepository matchRepo = Mockito.mock(MatchRecordRepository.class);
        matchingService = new MatchingService(interestRepo, matchRepo);
        matchingService.setWeights(0.35, 0.25, 0.20, 0.20);
    }

    private CreatorProfile buildProfile(Long id, String niche, String secondary, String city, Integer followers) {
        User u = new User();
        u.setId(id);
        CreatorProfile p = new CreatorProfile();
        p.setUser(u);
        p.setPrimaryNiche(niche);
        p.setSecondaryNiche(secondary);
        p.setLocation(city);
        p.setFollowerCount(followers);
        return p;
    }

    @Test
    void testSameNicheAndSameCityProducesExcellentMatch() {
        CreatorProfile a = buildProfile(1L, "Travel", "Photography", "Mumbai", 50000);
        CreatorProfile b = buildProfile(2L, "Travel", "Lifestyle", "Mumbai", 48000);

        MatchScoreResponse res = matchingService.calculateMatch(
                a, b, List.of("Reels Collab", "Travel Vlogs"), List.of("Reels Collab", "Travel Vlogs")
        );

        assertEquals(100.0, res.getNicheScore());
        assertEquals(100.0, res.getLocationScore());
        assertTrue(res.getOverallScore() >= 90.0);
        assertEquals("Excellent Match", res.getMatchLabel());
        assertTrue(res.getExplanations().stream().anyMatch(e -> e.contains("Same content niche")));
    }

    @Test
    void testRelatedNicheScores75() {
        CreatorProfile a = buildProfile(1L, "Travel", null, "Mumbai", 40000);
        CreatorProfile b = buildProfile(2L, "Photography", null, "Pune", 40000);

        assertEquals(75.0, matchingService.calculateNicheScore(a, b));
        assertEquals(70.0, matchingService.calculateLocationScore("Mumbai", "Pune")); // Same state Maharashtra
    }

    @Test
    void testUnrelatedNicheAndDifferentStates() {
        CreatorProfile a = buildProfile(1L, "Gaming", null, "Pune", 80000);
        CreatorProfile b = buildProfile(2L, "Food", null, "Chennai", 5000);

        assertEquals(25.0, matchingService.calculateNicheScore(a, b));
        assertEquals(30.0, matchingService.calculateLocationScore("Pune", "Chennai"));
        MatchScoreResponse res = matchingService.calculateMatch(a, b, List.of("Streams"), List.of("Baking"));
        assertTrue(res.getOverallScore() < 60.0);
        assertEquals("Low Compatibility", res.getMatchLabel());
    }

    @Test
    void testZeroFollowersAndMissingDataHandledSafely() {
        CreatorProfile a = buildProfile(1L, null, null, null, 0);
        CreatorProfile b = buildProfile(2L, "Fashion", null, "Delhi", null);

        MatchScoreResponse res = matchingService.calculateMatch(a, b, Collections.emptyList(), null);
        assertNotNull(res);
        assertTrue(res.getOverallScore() >= 0.0 && res.getOverallScore() <= 100.0);
        assertEquals(100.0, matchingService.calculateAudienceScore(0, 0));
    }
}

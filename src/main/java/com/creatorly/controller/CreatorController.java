package com.creatorly.controller;

import com.creatorly.dto.*;
import com.creatorly.security.CustomUserDetails;
import com.creatorly.service.CreatorProfileService;
import com.creatorly.service.DiscoveryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/creators")
public class CreatorController {

    private final CreatorProfileService profileService;
    private final DiscoveryService discoveryService;

    public CreatorController(CreatorProfileService profileService, DiscoveryService discoveryService) {
        this.profileService = profileService;
        this.discoveryService = discoveryService;
    }

    @GetMapping("/public-sample")
    public ResponseEntity<List<CreatorProfileResponse>> publicSamples() {
        return ResponseEntity.ok(profileService.getPublicSampleCreators());
    }

    @GetMapping
    public ResponseEntity<List<CreatorProfileResponse>> getAllCreators(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(profileService.getAllPublicCreators(user.getId()));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardSummaryDto> getDashboard(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(profileService.getDashboardSummary(user.getId()));
    }

    @GetMapping("/me")
    public ResponseEntity<CreatorProfileResponse> getMyProfile(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(profileService.getCreatorByUserId(user.getId(), user.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreatorProfileResponse> getCreatorById(@PathVariable Long id,
                                                                 @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(profileService.getCreatorByUserId(id, user.getId()));
    }

    @PostMapping("/profile")
    public ResponseEntity<CreatorProfileResponse> createProfile(@Valid @RequestBody CreatorProfileRequest req,
                                                                @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.createOrUpdateProfile(user.getId(), req));
    }

    @PutMapping("/profile")
    public ResponseEntity<CreatorProfileResponse> updateProfile(@Valid @RequestBody CreatorProfileRequest req,
                                                                @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(profileService.createOrUpdateProfile(user.getId(), req));
    }

    @PostMapping("/profile/picture")
    public ResponseEntity<Map<String, String>> uploadPicture(@RequestParam("file") MultipartFile file,
                                                             @AuthenticationPrincipal CustomUserDetails user) {
        String url = profileService.uploadProfilePicture(user.getId(), file);
        return ResponseEntity.ok(Map.of("profilePicture", url, "message", "Profile picture updated."));
    }

    @GetMapping("/search")
    public ResponseEntity<List<CreatorProfileResponse>> search(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String niche,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minFollowers,
            @RequestParam(required = false) Integer maxFollowers,
            @RequestParam(required = false) String contentType,
            @RequestParam(required = false) String collabPref,
            @RequestParam(required = false) String audienceCategory,
            @RequestParam(required = false, defaultValue = "highest_match") String sortBy) {
        return ResponseEntity.ok(discoveryService.searchCreators(
                user.getId(), q, niche, location, minFollowers, maxFollowers,
                contentType, collabPref, audienceCategory, sortBy));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<CreatorProfileResponse>> recommendations(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(discoveryService.getRecommendations(user.getId()));
    }

    @GetMapping("/{id}/match-score")
    public ResponseEntity<MatchScoreResponse> matchScore(@PathVariable Long id,
                                                         @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(discoveryService.getMatchScore(user.getId(), id));
    }
}

package com.creatorly.service;

import com.creatorly.dto.*;
import com.creatorly.entity.CreatorPost;
import com.creatorly.entity.CreatorProfile;
import com.creatorly.entity.User;
import com.creatorly.entity.UserInterest;
import com.creatorly.exception.BadRequestException;
import com.creatorly.exception.ResourceNotFoundException;
import com.creatorly.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CreatorProfileService {

    private final UserRepository userRepository;
    private final CreatorProfileRepository profileRepository;
    private final UserInterestRepository interestRepository;
    private final CollaborationRequestRepository collabRepository;
    private final MessageRepository messageRepository;
    private final NotificationService notificationService;
    private final MatchingService matchingService;
    private final CreatorPostRepository postRepository;

    @Value("${creatorly.upload.dir:uploads/profiles}")
    private String uploadDir;

    private static final Set<String> ALLOWED_MIME = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    public CreatorProfileService(UserRepository userRepository,
                                 CreatorProfileRepository profileRepository,
                                 UserInterestRepository interestRepository,
                                 CollaborationRequestRepository collabRepository,
                                 MessageRepository messageRepository,
                                 NotificationService notificationService,
                                 MatchingService matchingService,
                                 CreatorPostRepository postRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.interestRepository = interestRepository;
        this.collabRepository = collabRepository;
        this.messageRepository = messageRepository;
        this.notificationService = notificationService;
        this.matchingService = matchingService;
        this.postRepository = postRepository;
    }

    @Transactional
    public CreatorProfileResponse createOrUpdateProfile(Long currentUserId, CreatorProfileRequest req) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (req.getFullName() != null && !req.getFullName().isBlank()) {
            user.setFullName(req.getFullName().trim());
            userRepository.save(user);
        }

        CreatorProfile profile = profileRepository.findByUserId(currentUserId).orElseGet(() -> {
            CreatorProfile p = new CreatorProfile();
            p.setUser(user);
            p.setProfilePicture("https://ui-avatars.com/api/?name=" + user.getFullName().replace(" ", "+") + "&background=D62976&color=fff&size=256");
            p.setPostsCount(12);
            p.setFollowingCount(180);
            p.setProfileViews(45);
            return p;
        });

        profile.setBio(req.getBio());
        if (req.getProfilePicture() != null && !req.getProfilePicture().isBlank()) {
            profile.setProfilePicture(req.getProfilePicture().trim());
        }
        profile.setLocation(req.getLocation().trim());
        profile.setCountry(req.getCountry() != null && !req.getCountry().isBlank() ? req.getCountry().trim() : "India");
        profile.setPrimaryNiche(req.getPrimaryNiche().trim());
        profile.setSecondaryNiche(req.getSecondaryNiche());
        profile.setInstagramUsername(req.getInstagramUsername());
        profile.setOtherSocialLinks(req.getOtherSocialLinks());
        profile.setFollowerCount(req.getFollowerCount() != null ? req.getFollowerCount() : 0);
        profile.setContentType(req.getContentType().trim());
        profile.setCollaborationPreferences(req.getCollaborationPreferences());
        profile.setPreferredCollabLocation(req.getPreferredCollabLocation());
        profile.setAudienceCategory(req.getAudienceCategory());
        profile.setProfileVisibility(req.getProfileVisibility() != null ? req.getProfileVisibility() : "PUBLIC");

        CreatorProfile saved = profileRepository.save(profile);

        if (req.getInterests() != null) {
            interestRepository.deleteByUserId(currentUserId);
            for (String item : req.getInterests()) {
                if (item != null && !item.isBlank()) {
                    interestRepository.save(new UserInterest(user, item.trim()));
                }
            }
        }
        return toDto(saved, null);
    }

    @Transactional
    public String uploadProfilePicture(Long currentUserId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select an image file to upload.");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BadRequestException("File size exceeds 5MB limit.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Only JPG, PNG, WEBP, and GIF images are allowed.");
        }

        CreatorProfile profile = profileRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Please complete onboarding before uploading a photo."));

        try {
            Path dirPath = Paths.get(uploadDir).toAbsolutePath();
            Files.createDirectories(dirPath);
            String ext = contentType.equals("image/png") ? ".png" : contentType.equals("image/webp") ? ".webp" : ".jpg";
            String filename = "creator_" + currentUserId + "_" + System.currentTimeMillis() + ext;
            Path target = dirPath.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String publicUrl = "/uploads/profiles/" + filename;
            profile.setProfilePicture(publicUrl);
            profileRepository.save(profile);
            return publicUrl;
        } catch (IOException e) {
            throw new BadRequestException("Failed to save uploaded image: " + e.getMessage());
        }
    }

    @Transactional
    public CreatorProfileResponse getCreatorByUserId(Long targetUserId, Long viewerUserId) {
        CreatorProfile target = profileRepository.findByUserId(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator profile not found."));

        MatchScoreResponse match = null;
        if (viewerUserId != null && !viewerUserId.equals(targetUserId)) {
            target.setProfileViews((target.getProfileViews() == null ? 0 : target.getProfileViews()) + 1);
            profileRepository.save(target);

            Optional<CreatorProfile> viewerProfile = profileRepository.findByUserId(viewerUserId);
            if (viewerProfile.isPresent()) {
                match = matchingService.calculateAndPersistMatch(viewerProfile.get(), target);
            }
        }
        return toDto(target, match);
    }

    public List<CreatorProfileResponse> getAllPublicCreators(Long excludeUserId) {
        Optional<CreatorProfile> viewerOpt = excludeUserId != null
                ? profileRepository.findByUserId(excludeUserId)
                : Optional.empty();

        List<CreatorProfile> profiles = excludeUserId != null
                ? profileRepository.findByUserIdNotAndProfileVisibility(excludeUserId, "PUBLIC")
                : profileRepository.findAll();

        return profiles.stream().map(p -> {
            MatchScoreResponse match = viewerOpt.map(v -> matchingService.calculateAndPersistMatch(v, p)).orElse(null);
            return toDto(p, match);
        }).collect(Collectors.toList());
    }

    public List<CreatorProfileResponse> getPublicSampleCreators() {
        return profileRepository.findAll().stream()
                .filter(p -> "PUBLIC".equalsIgnoreCase(p.getProfileVisibility()))
                .limit(6)
                .map(p -> toDto(p, null))
                .collect(Collectors.toList());
    }

    public DashboardSummaryDto getDashboardSummary(Long currentUserId) {
        CreatorProfile myProfile = profileRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Creator profile not found. Please complete onboarding."));

        DashboardSummaryDto dto = new DashboardSummaryDto();
        dto.setCurrentUser(toDto(myProfile, null));
        dto.setProfileViews(myProfile.getProfileViews() != null ? myProfile.getProfileViews() : 0);
        dto.setRequestsSent(collabRepository.countBySenderId(currentUserId));
        dto.setRequestsReceived(collabRepository.countByReceiverId(currentUserId));
        long accepted = collabRepository.countAcceptedByUserId(currentUserId);
        dto.setSuccessfulCollaborations(accepted);
        dto.setConnectionsCount(accepted);
        dto.setUnreadNotifications(notificationService.getUnreadCount(currentUserId));
        dto.setUnreadMessages(messageRepository.countByReceiverIdAndIsReadFalse(currentUserId));

        List<CreatorProfile> others = profileRepository.findByUserIdNotAndProfileVisibility(currentUserId, "PUBLIC");
        List<CreatorProfileResponse> scored = others.stream()
                .map(p -> toDto(p, matchingService.calculateAndPersistMatch(myProfile, p)))
                .sorted(Comparator.comparingDouble((CreatorProfileResponse c) ->
                        c.getMatchScore() != null ? c.getMatchScore().getOverallScore() : 0.0).reversed())
                .collect(Collectors.toList());

        List<CreatorProfileResponse> featured = scored.stream()
                .filter(c -> Boolean.TRUE.equals(c.getFeatured()))
                .limit(10)
                .collect(Collectors.toList());
        if (featured.isEmpty()) {
            featured = scored.stream().limit(8).collect(Collectors.toList());
        }
        dto.setFeaturedCreators(featured);
        dto.setRecommendedCreators(scored.stream().limit(6).collect(Collectors.toList()));
        dto.setRecentActivity(notificationService.getUserNotifications(currentUserId).stream().limit(5).collect(Collectors.toList()));
        dto.setFeedPosts(getFeedPosts(myProfile));
        return dto;
    }

    public List<FeedPostDto> getFeedPosts(CreatorProfile viewerProfile) {
        List<CreatorPost> posts = postRepository.findAllByOrderByCreatedAtDesc();
        List<FeedPostDto> result = new ArrayList<>();
        for (CreatorPost post : posts) {
            Optional<CreatorProfile> authorProfOpt = profileRepository.findByUserId(post.getUser().getId());
            if (authorProfOpt.isEmpty()) continue;
            CreatorProfile authorProf = authorProfOpt.get();

            FeedPostDto f = new FeedPostDto();
            f.setId(post.getId());
            f.setCreatorUserId(post.getUser().getId());
            f.setCreatorName(post.getUser().getFullName());
            f.setCreatorUsername(post.getUser().getUsername());
            f.setCreatorAvatar(authorProf.getProfilePicture());
            f.setCreatorLocation(authorProf.getLocation());
            f.setCreatorFollowers(authorProf.getFollowerCount());
            f.setImageUrl(post.getImageUrl());
            f.setCaption(post.getCaption());
            f.setNiche(post.getNiche());
            f.setCollabCall(post.getCollabCall());
            f.setLikesCount(post.getLikesCount());
            f.setCreatedAt(post.getCreatedAt());

            if (viewerProfile != null && !viewerProfile.getUser().getId().equals(post.getUser().getId())) {
                MatchScoreResponse m = matchingService.calculateAndPersistMatch(viewerProfile, authorProf);
                f.setMatchScore(m.getOverallScore());
                f.setMatchLabel(m.getMatchLabel());
            }
            result.add(f);
        }
        return result;
    }

    public CreatorProfileResponse toDto(CreatorProfile p, MatchScoreResponse match) {
        CreatorProfileResponse dto = new CreatorProfileResponse();
        dto.setUserId(p.getUser().getId());
        dto.setProfileId(p.getId());
        dto.setFullName(p.getUser().getFullName());
        dto.setUsername(p.getUser().getUsername());
        dto.setBio(p.getBio());
        dto.setProfilePicture(p.getProfilePicture());
        dto.setLocation(p.getLocation());
        dto.setCountry(p.getCountry());
        dto.setPrimaryNiche(p.getPrimaryNiche());
        dto.setSecondaryNiche(p.getSecondaryNiche());
        dto.setInstagramUsername(p.getInstagramUsername());
        dto.setOtherSocialLinks(p.getOtherSocialLinks());
        dto.setFollowerCount(p.getFollowerCount());
        dto.setPostsCount(p.getPostsCount());
        dto.setFollowingCount(p.getFollowingCount());
        dto.setContentType(p.getContentType());
        dto.setCollaborationPreferences(p.getCollaborationPreferences());
        dto.setPreferredCollabLocation(p.getPreferredCollabLocation());
        dto.setAudienceCategory(p.getAudienceCategory());
        dto.setProfileVisibility(p.getProfileVisibility());
        dto.setProfileViews(p.getProfileViews());
        dto.setFeatured(p.getFeatured());
        dto.setJoinedAt(p.getUser().getCreatedAt());
        dto.setInterests(interestRepository.findByUserId(p.getUser().getId())
                .stream().map(UserInterest::getInterestName).collect(Collectors.toList()));
        dto.setMatchScore(match);
        return dto;
    }
}

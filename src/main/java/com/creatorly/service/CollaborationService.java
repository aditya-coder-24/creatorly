package com.creatorly.service;

import com.creatorly.dto.CollaborationRequestDto;
import com.creatorly.dto.CollaborationResponseDto;
import com.creatorly.entity.CollaborationRequest;
import com.creatorly.entity.CollaborationStatus;
import com.creatorly.entity.CreatorProfile;
import com.creatorly.entity.User;
import com.creatorly.exception.BadRequestException;
import com.creatorly.exception.ResourceNotFoundException;
import com.creatorly.exception.UnauthorizedActionException;
import com.creatorly.repository.CollaborationRequestRepository;
import com.creatorly.repository.CreatorProfileRepository;
import com.creatorly.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CollaborationService {

    private final CollaborationRequestRepository collabRepository;
    private final UserRepository userRepository;
    private final CreatorProfileRepository profileRepository;
    private final NotificationService notificationService;

    public CollaborationService(CollaborationRequestRepository collabRepository,
                                UserRepository userRepository,
                                CreatorProfileRepository profileRepository,
                                NotificationService notificationService) {
        this.collabRepository = collabRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public CollaborationResponseDto sendRequest(Long senderId, CollaborationRequestDto dto) {
        if (senderId.equals(dto.getReceiverId())) {
            throw new BadRequestException("You cannot send a collaboration request to yourself.");
        }
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found."));
        User receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient creator not found."));

        if (collabRepository.existsBySenderIdAndReceiverIdAndStatus(senderId, dto.getReceiverId(), CollaborationStatus.PENDING)) {
            throw new BadRequestException("You already have a pending collaboration request with this creator.");
        }

        CollaborationRequest req = new CollaborationRequest();
        req.setSender(sender);
        req.setReceiver(receiver);
        req.setCollaborationIdea(dto.getCollaborationIdea().trim());
        req.setMessage(dto.getMessage().trim());
        req.setStatus(CollaborationStatus.PENDING);

        CollaborationRequest saved = collabRepository.save(req);
        notificationService.createNotification(
                receiver,
                "COLLAB_REQUEST",
                sender.getFullName() + " (@" + sender.getUsername() + ") sent you a collaboration request: '" + saved.getCollaborationIdea() + "'",
                saved.getId()
        );
        return toDto(saved);
    }

    public List<CollaborationResponseDto> getReceivedRequests(Long userId) {
        return collabRepository.findByReceiverIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<CollaborationResponseDto> getSentRequests(Long userId) {
        return collabRepository.findBySenderIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public CollaborationResponseDto acceptRequest(Long requestId, Long currentUserId) {
        CollaborationRequest req = collabRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Collaboration request not found."));

        if (!req.getReceiver().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("Only the recipient can accept this collaboration request.");
        }
        if (req.getStatus() != CollaborationStatus.PENDING) {
            throw new BadRequestException("Only PENDING requests can be accepted.");
        }

        req.setStatus(CollaborationStatus.ACCEPTED);
        CollaborationRequest saved = collabRepository.save(req);
        notificationService.createNotification(
                req.getSender(),
                "COLLAB_ACCEPTED",
                req.getReceiver().getFullName() + " accepted your collaboration request! You can now message them.",
                saved.getId()
        );
        return toDto(saved);
    }

    @Transactional
    public CollaborationResponseDto rejectRequest(Long requestId, Long currentUserId) {
        CollaborationRequest req = collabRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Collaboration request not found."));

        if (!req.getReceiver().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("Only the recipient can reject this collaboration request.");
        }
        if (req.getStatus() != CollaborationStatus.PENDING) {
            throw new BadRequestException("Only PENDING requests can be rejected.");
        }

        req.setStatus(CollaborationStatus.REJECTED);
        CollaborationRequest saved = collabRepository.save(req);
        notificationService.createNotification(
                req.getSender(),
                "COLLAB_REJECTED",
                req.getReceiver().getFullName() + " declined your collaboration request.",
                saved.getId()
        );
        return toDto(saved);
    }

    @Transactional
    public CollaborationResponseDto cancelRequest(Long requestId, Long currentUserId) {
        CollaborationRequest req = collabRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Collaboration request not found."));

        if (!req.getSender().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("Only the sender can cancel this collaboration request.");
        }
        if (req.getStatus() != CollaborationStatus.PENDING) {
            throw new BadRequestException("Only PENDING requests can be cancelled.");
        }

        req.setStatus(CollaborationStatus.CANCELLED);
        return toDto(collabRepository.save(req));
    }

    private CollaborationResponseDto toDto(CollaborationRequest req) {
        CollaborationResponseDto dto = new CollaborationResponseDto();
        dto.setId(req.getId());
        dto.setSenderId(req.getSender().getId());
        dto.setSenderName(req.getSender().getFullName());
        dto.setSenderUsername(req.getSender().getUsername());
        dto.setReceiverId(req.getReceiver().getId());
        dto.setReceiverName(req.getReceiver().getFullName());
        dto.setReceiverUsername(req.getReceiver().getUsername());
        dto.setCollaborationIdea(req.getCollaborationIdea());
        dto.setMessage(req.getMessage());
        dto.setStatus(req.getStatus().name());
        dto.setCreatedAt(req.getCreatedAt());
        dto.setUpdatedAt(req.getUpdatedAt());

        profileRepository.findByUserId(req.getSender().getId()).ifPresent(p -> {
            dto.setSenderAvatar(p.getProfilePicture());
            dto.setSenderNiche(p.getPrimaryNiche());
        });
        profileRepository.findByUserId(req.getReceiver().getId()).ifPresent(p -> {
            dto.setReceiverAvatar(p.getProfilePicture());
            dto.setReceiverNiche(p.getPrimaryNiche());
        });
        return dto;
    }
}

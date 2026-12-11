package com.creatorly.service;

import com.creatorly.dto.CollaborationRequestDto;
import com.creatorly.entity.CollaborationRequest;
import com.creatorly.entity.CollaborationStatus;
import com.creatorly.entity.User;
import com.creatorly.exception.BadRequestException;
import com.creatorly.exception.UnauthorizedActionException;
import com.creatorly.repository.CollaborationRequestRepository;
import com.creatorly.repository.CreatorProfileRepository;
import com.creatorly.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CollaborationServiceTest {

    private CollaborationRequestRepository collabRepo;
    private UserRepository userRepo;
    private CreatorProfileRepository profileRepo;
    private NotificationService notifService;
    private CollaborationService collaborationService;

    @BeforeEach
    void setUp() {
        collabRepo = Mockito.mock(CollaborationRequestRepository.class);
        userRepo = Mockito.mock(UserRepository.class);
        profileRepo = Mockito.mock(CreatorProfileRepository.class);
        notifService = Mockito.mock(NotificationService.class);
        collaborationService = new CollaborationService(collabRepo, userRepo, profileRepo, notifService);
    }

    @Test
    void testPreventSelfCollaborationRequest() {
        CollaborationRequestDto dto = new CollaborationRequestDto();
        dto.setReceiverId(1L);
        dto.setCollaborationIdea("Test");
        dto.setMessage("Hello");

        assertThrows(BadRequestException.class, () -> collaborationService.sendRequest(1L, dto));
    }

    @Test
    void testPreventDuplicatePendingRequest() {
        User u1 = new User(); u1.setId(1L);
        User u2 = new User(); u2.setId(2L);
        when(userRepo.findById(1L)).thenReturn(Optional.of(u1));
        when(userRepo.findById(2L)).thenReturn(Optional.of(u2));
        when(collabRepo.existsBySenderIdAndReceiverIdAndStatus(1L, 2L, CollaborationStatus.PENDING)).thenReturn(true);

        CollaborationRequestDto dto = new CollaborationRequestDto();
        dto.setReceiverId(2L);
        dto.setCollaborationIdea("Reel Collab");
        dto.setMessage("Let's collaborate");

        assertThrows(BadRequestException.class, () -> collaborationService.sendRequest(1L, dto));
    }

    @Test
    void testOnlyRecipientCanAcceptRequest() {
        User sender = new User(); sender.setId(1L);
        User receiver = new User(); receiver.setId(2L);
        CollaborationRequest req = new CollaborationRequest();
        req.setId(10L);
        req.setSender(sender);
        req.setReceiver(receiver);
        req.setStatus(CollaborationStatus.PENDING);

        when(collabRepo.findById(10L)).thenReturn(Optional.of(req));
        assertThrows(UnauthorizedActionException.class, () -> collaborationService.acceptRequest(10L, 1L));
    }
}

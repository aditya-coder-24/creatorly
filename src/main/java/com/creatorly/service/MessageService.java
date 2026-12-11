package com.creatorly.service;

import com.creatorly.dto.ConversationSummaryDto;
import com.creatorly.dto.MessageRequestDto;
import com.creatorly.dto.MessageResponseDto;
import com.creatorly.entity.*;
import com.creatorly.exception.BadRequestException;
import com.creatorly.exception.ResourceNotFoundException;
import com.creatorly.exception.UnauthorizedActionException;
import com.creatorly.repository.CollaborationRequestRepository;
import com.creatorly.repository.CreatorProfileRepository;
import com.creatorly.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final CollaborationRequestRepository collabRepository;
    private final CreatorProfileRepository profileRepository;
    private final NotificationService notificationService;

    public MessageService(MessageRepository messageRepository,
                          CollaborationRequestRepository collabRepository,
                          CreatorProfileRepository profileRepository,
                          NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.collabRepository = collabRepository;
        this.profileRepository = profileRepository;
        this.notificationService = notificationService;
    }

    public List<ConversationSummaryDto> getConversations(Long currentUserId) {
        List<CollaborationRequest> accepted = collabRepository.findAcceptedByUserId(currentUserId);
        List<ConversationSummaryDto> result = new ArrayList<>();

        for (CollaborationRequest c : accepted) {
            User partner = c.getSender().getId().equals(currentUserId) ? c.getReceiver() : c.getSender();
            ConversationSummaryDto dto = new ConversationSummaryDto();
            dto.setConversationId(c.getId());
            dto.setPartnerUserId(partner.getId());
            dto.setPartnerName(partner.getFullName());
            dto.setPartnerUsername(partner.getUsername());
            dto.setCollaborationIdea(c.getCollaborationIdea());

            profileRepository.findByUserId(partner.getId()).ifPresent(p -> {
                dto.setPartnerAvatar(p.getProfilePicture());
                dto.setPartnerNiche(p.getPrimaryNiche());
            });

            Optional<Message> lastOpt = messageRepository.findTopByCollaborationRequestIdOrderBySentAtDesc(c.getId());
            if (lastOpt.isPresent()) {
                dto.setLastMessage(lastOpt.get().getMessageContent());
                dto.setLastMessageAt(lastOpt.get().getSentAt());
            } else {
                dto.setLastMessage("Collaboration accepted! Say hello.");
                dto.setLastMessageAt(c.getUpdatedAt());
            }
            dto.setUnreadCount(messageRepository.countByCollaborationRequestIdAndReceiverIdAndIsReadFalse(c.getId(), currentUserId));
            result.add(dto);
        }
        return result;
    }

    @Transactional
    public List<MessageResponseDto> getMessages(Long conversationId, Long currentUserId) {
        CollaborationRequest collab = validateConversationAccess(conversationId, currentUserId);
        List<Message> messages = messageRepository.findByCollaborationRequestIdOrderBySentAtAsc(collab.getId());

        // Mark received messages as read
        for (Message m : messages) {
            if (m.getReceiver().getId().equals(currentUserId) && !Boolean.TRUE.equals(m.getIsRead())) {
                m.setIsRead(true);
            }
        }
        messageRepository.saveAll(messages);

        return messages.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public MessageResponseDto sendMessage(Long senderId, MessageRequestDto dto) {
        CollaborationRequest collab = validateConversationAccess(dto.getCollaborationRequestId(), senderId);
        User sender = collab.getSender().getId().equals(senderId) ? collab.getSender() : collab.getReceiver();
        User receiver = collab.getSender().getId().equals(senderId) ? collab.getReceiver() : collab.getSender();

        Message msg = new Message();
        msg.setCollaborationRequest(collab);
        msg.setSender(sender);
        msg.setReceiver(receiver);
        msg.setMessageContent(dto.getMessageContent().trim());
        msg.setIsRead(false);

        Message saved = messageRepository.save(msg);
        notificationService.createNotification(
                receiver,
                "NEW_MESSAGE",
                "New message from " + sender.getFullName() + ": " + truncate(saved.getMessageContent(), 60),
                collab.getId()
        );
        return toDto(saved);
    }

    private CollaborationRequest validateConversationAccess(Long conversationId, Long userId) {
        CollaborationRequest collab = collabRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found."));
        boolean isParticipant = collab.getSender().getId().equals(userId) || collab.getReceiver().getId().equals(userId);
        if (!isParticipant) {
            throw new UnauthorizedActionException("You are not authorized to access this conversation.");
        }
        if (collab.getStatus() != CollaborationStatus.ACCEPTED) {
            throw new BadRequestException("Messaging is available only after a collaboration request is accepted.");
        }
        return collab;
    }

    private MessageResponseDto toDto(Message m) {
        MessageResponseDto dto = new MessageResponseDto();
        dto.setId(m.getId());
        dto.setCollaborationRequestId(m.getCollaborationRequest().getId());
        dto.setSenderId(m.getSender().getId());
        dto.setSenderName(m.getSender().getFullName());
        dto.setSenderUsername(m.getSender().getUsername());
        dto.setReceiverId(m.getReceiver().getId());
        dto.setReceiverName(m.getReceiver().getFullName());
        dto.setMessageContent(m.getMessageContent());
        dto.setSentAt(m.getSentAt());
        dto.setIsRead(m.getIsRead());
        return dto;
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}

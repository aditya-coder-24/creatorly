package com.creatorly.dto;

import java.time.LocalDateTime;

public class ConversationSummaryDto {
    private Long conversationId;
    private Long partnerUserId;
    private String partnerName;
    private String partnerUsername;
    private String partnerAvatar;
    private String partnerNiche;
    private String collaborationIdea;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private long unreadCount;

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
    public Long getPartnerUserId() { return partnerUserId; }
    public void setPartnerUserId(Long partnerUserId) { this.partnerUserId = partnerUserId; }
    public String getPartnerName() { return partnerName; }
    public void setPartnerName(String partnerName) { this.partnerName = partnerName; }
    public String getPartnerUsername() { return partnerUsername; }
    public void setPartnerUsername(String partnerUsername) { this.partnerUsername = partnerUsername; }
    public String getPartnerAvatar() { return partnerAvatar; }
    public void setPartnerAvatar(String partnerAvatar) { this.partnerAvatar = partnerAvatar; }
    public String getPartnerNiche() { return partnerNiche; }
    public void setPartnerNiche(String partnerNiche) { this.partnerNiche = partnerNiche; }
    public String getCollaborationIdea() { return collaborationIdea; }
    public void setCollaborationIdea(String collaborationIdea) { this.collaborationIdea = collaborationIdea; }
    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }
    public LocalDateTime getLastMessageAt() { return lastMessageAt; }
    public void setLastMessageAt(LocalDateTime lastMessageAt) { this.lastMessageAt = lastMessageAt; }
    public long getUnreadCount() { return unreadCount; }
    public void setUnreadCount(long unreadCount) { this.unreadCount = unreadCount; }
}

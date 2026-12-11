package com.creatorly.dto;

import java.time.LocalDateTime;

public class CollaborationResponseDto {
    private Long id;
    private Long senderId;
    private String senderName;
    private String senderUsername;
    private String senderAvatar;
    private String senderNiche;
    private Long receiverId;
    private String receiverName;
    private String receiverUsername;
    private String receiverAvatar;
    private String receiverNiche;
    private String collaborationIdea;
    private String message;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getSenderUsername() { return senderUsername; }
    public void setSenderUsername(String senderUsername) { this.senderUsername = senderUsername; }
    public String getSenderAvatar() { return senderAvatar; }
    public void setSenderAvatar(String senderAvatar) { this.senderAvatar = senderAvatar; }
    public String getSenderNiche() { return senderNiche; }
    public void setSenderNiche(String senderNiche) { this.senderNiche = senderNiche; }
    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getReceiverUsername() { return receiverUsername; }
    public void setReceiverUsername(String receiverUsername) { this.receiverUsername = receiverUsername; }
    public String getReceiverAvatar() { return receiverAvatar; }
    public void setReceiverAvatar(String receiverAvatar) { this.receiverAvatar = receiverAvatar; }
    public String getReceiverNiche() { return receiverNiche; }
    public void setReceiverNiche(String receiverNiche) { this.receiverNiche = receiverNiche; }
    public String getCollaborationIdea() { return collaborationIdea; }
    public void setCollaborationIdea(String collaborationIdea) { this.collaborationIdea = collaborationIdea; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

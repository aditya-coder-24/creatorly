package com.creatorly.dto;

import java.time.LocalDateTime;

public class MessageResponseDto {
    private Long id;
    private Long collaborationRequestId;
    private Long senderId;
    private String senderName;
    private String senderUsername;
    private Long receiverId;
    private String receiverName;
    private String messageContent;
    private LocalDateTime sentAt;
    private Boolean isRead;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCollaborationRequestId() { return collaborationRequestId; }
    public void setCollaborationRequestId(Long collaborationRequestId) { this.collaborationRequestId = collaborationRequestId; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getSenderUsername() { return senderUsername; }
    public void setSenderUsername(String senderUsername) { this.senderUsername = senderUsername; }
    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getMessageContent() { return messageContent; }
    public void setMessageContent(String messageContent) { this.messageContent = messageContent; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
}

package com.creatorly.dto;

import jakarta.validation.constraints.*;

public class MessageRequestDto {
    @NotNull(message = "Conversation (collaboration) ID is required")
    private Long collaborationRequestId;

    @NotBlank(message = "Message cannot be empty")
    @Size(max = 2000, message = "Message cannot exceed 2000 characters")
    private String messageContent;

    public Long getCollaborationRequestId() { return collaborationRequestId; }
    public void setCollaborationRequestId(Long collaborationRequestId) { this.collaborationRequestId = collaborationRequestId; }
    public String getMessageContent() { return messageContent; }
    public void setMessageContent(String messageContent) { this.messageContent = messageContent; }
}

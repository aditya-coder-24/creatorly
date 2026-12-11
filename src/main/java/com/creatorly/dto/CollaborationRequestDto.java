package com.creatorly.dto;

import jakarta.validation.constraints.*;

public class CollaborationRequestDto {
    @NotNull(message = "Recipient creator ID is required")
    private Long receiverId;

    @NotBlank(message = "Collaboration idea is required")
    @Size(max = 300, message = "Collaboration idea cannot exceed 300 characters")
    private String collaborationIdea;

    @NotBlank(message = "Personal message is required")
    @Size(max = 1000, message = "Message cannot exceed 1000 characters")
    private String message;

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }
    public String getCollaborationIdea() { return collaborationIdea; }
    public void setCollaborationIdea(String collaborationIdea) { this.collaborationIdea = collaborationIdea; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

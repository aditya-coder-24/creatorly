package com.creatorly.controller;

import com.creatorly.dto.ConversationSummaryDto;
import com.creatorly.dto.MessageRequestDto;
import com.creatorly.dto.MessageResponseDto;
import com.creatorly.security.CustomUserDetails;
import com.creatorly.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummaryDto>> conversations(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(messageService.getConversations(user.getId()));
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<List<MessageResponseDto>> getMessages(@PathVariable Long conversationId,
                                                                @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(messageService.getMessages(conversationId, user.getId()));
    }

    @PostMapping
    public ResponseEntity<MessageResponseDto> send(@Valid @RequestBody MessageRequestDto dto,
                                                   @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messageService.sendMessage(user.getId(), dto));
    }
}

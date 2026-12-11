package com.creatorly.controller;

import com.creatorly.dto.CollaborationRequestDto;
import com.creatorly.dto.CollaborationResponseDto;
import com.creatorly.security.CustomUserDetails;
import com.creatorly.service.CollaborationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collaborations")
public class CollaborationController {

    private final CollaborationService collaborationService;

    public CollaborationController(CollaborationService collaborationService) {
        this.collaborationService = collaborationService;
    }

    @PostMapping
    public ResponseEntity<CollaborationResponseDto> send(@Valid @RequestBody CollaborationRequestDto dto,
                                                         @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(collaborationService.sendRequest(user.getId(), dto));
    }

    @GetMapping("/received")
    public ResponseEntity<List<CollaborationResponseDto>> received(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(collaborationService.getReceivedRequests(user.getId()));
    }

    @GetMapping("/sent")
    public ResponseEntity<List<CollaborationResponseDto>> sent(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(collaborationService.getSentRequests(user.getId()));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<CollaborationResponseDto> accept(@PathVariable Long id,
                                                           @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(collaborationService.acceptRequest(id, user.getId()));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<CollaborationResponseDto> reject(@PathVariable Long id,
                                                           @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(collaborationService.rejectRequest(id, user.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CollaborationResponseDto> cancel(@PathVariable Long id,
                                                           @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(collaborationService.cancelRequest(id, user.getId()));
    }
}

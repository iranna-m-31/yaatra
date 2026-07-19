package com.yaatraa.controller;

import com.yaatraa.api.ProviderMessageService;
import com.yaatraa.model.ProviderMessage;
import com.yaatraa.security.Role;
import com.yaatraa.security.UserPrincipal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/providers/messages")
public class ProviderMessageController {

    private final com.yaatraa.api.ProviderMessageService providerMessageService;
    private final com.yaatraa.repo.ProviderMessageRepository providerMessageRepository;

    public ProviderMessageController(
            com.yaatraa.api.ProviderMessageService providerMessageService,
            com.yaatraa.repo.ProviderMessageRepository providerMessageRepository) {
        this.providerMessageService = providerMessageService;
        this.providerMessageRepository = providerMessageRepository;
    }

    @GetMapping("/conversation/{bookingId}")
    public ResponseEntity<List<ProviderMessage>> getConversation(
            @PathVariable String bookingId,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<ProviderMessage> messages = providerMessageService.getConversation(bookingId);
        return ResponseEntity.ok(messages);
    }

    @PostMapping
    public ResponseEntity<ProviderMessage> sendMessage(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody ProviderMessage message) {
        message.setSenderId(principal.getId());
        message.setSenderRole(principal.getRole().name());
        if (message.getRecipientRole() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "recipientRole required");
        }
        if (message.getRecipientId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "recipientId required");
        }
        if (message.getContent() == null || message.getContent().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "content required");
        }
        if (message.getBookingId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "bookingId required");
        }
        if (message.getId() == null) {
            message.setId(UUID.randomUUID().toString());
        }
        message.setTimestamp(java.time.Instant.now());
        providerMessageService.sendMessage(message);
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @PostMapping("/{messageId}/read")
    public ResponseEntity<Void> markAsRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String messageId) {
        providerMessageService.markAsRead(messageId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Integer>> getUnreadCount(@AuthenticationPrincipal UserPrincipal principal) {
        int count = providerMessageService.getUnreadCount(principal.getId());
        return ResponseEntity.ok(Map.of("count", count));
    }
}
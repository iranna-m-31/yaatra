package com.yaatraa.service;

import com.yaatraa.api.ProviderMessageService;
import com.yaatraa.model.ProviderMessage;
import com.yaatraa.repo.ProviderMessageRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ProviderMessageServiceImpl implements ProviderMessageService {

    private final ProviderMessageRepository providerMessageRepository;

    public ProviderMessageServiceImpl(ProviderMessageRepository providerMessageRepository) {
        this.providerMessageRepository = providerMessageRepository;
    }

    @Override
    public List<com.yaatraa.model.ProviderMessage> getConversation(String bookingId) {
        return providerMessageRepository.findByBookingId(bookingId);
    }

    @Override
    public void sendMessage(com.yaatraa.model.ProviderMessage message) {
        if (message.getId() == null) {
            message.setId(UUID.randomUUID().toString());
        }
        if (message.getTimestamp() == null) {
            message.setTimestamp(java.time.Instant.now());
        }
        providerMessageRepository.save(message);
    }

    @Override
    public void markAsRead(String messageId) {
        providerMessageRepository.markAsRead(messageId);
    }

    @Override
    public int getUnreadCount(String recipientId) {
        return providerMessageRepository.countUnreadByRecipient(recipientId);
    }
}
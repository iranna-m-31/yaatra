package com.yaatraa.api;

import com.yaatraa.model.ProviderMessage;
import java.util.List;
import java.time.LocalDate;

public interface ProviderMessageService {
    List<com.yaatraa.model.ProviderMessage> getConversation(String bookingId);
    void sendMessage(com.yaatraa.model.ProviderMessage message);
    void markAsRead(String messageId);
    int getUnreadCount(String recipientId);
}
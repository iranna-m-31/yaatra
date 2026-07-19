package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderMessage {
    private String id;
    private String bookingId;
    private String senderId;
    private String senderRole; // TRAVELLER or PROVIDER
    private String recipientId;
    private String recipientRole;
    private String content;
    private Instant timestamp;
    private Boolean read;
}
package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class DisputeMessage {
    private String id;
    private String disputeId;
    private String senderId;
    private String senderRole;
    private String content;
    private Instant createdAt;
}
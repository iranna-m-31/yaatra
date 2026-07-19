package com.yaatraa.model;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAnalyticsEvent {
    private String id;
    private String eventType;
    private String userId;
    private String sessionId;
    private JsonNode properties;
    private Instant timestamp;
}
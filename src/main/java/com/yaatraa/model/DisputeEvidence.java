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
public class DisputeEvidence {
    private String id;
    private String disputeId;
    private String uploadedBy;
    private String fileUrl;
    private String fileType;
    private String description;
    private Instant uploadedAt;
}
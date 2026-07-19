package com.yaatraa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SitemapUrl {
    private String id;
    private String url;
    private String changeFreq;
    private BigDecimal priority;
    private Instant lastModified;
    private Boolean includeInSitemap;
    private Instant createdAt;
}
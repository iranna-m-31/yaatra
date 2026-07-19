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
public class SeoPage {
    private String id;
    private String slug;
    private String pageType;
    private String region;
    private String placeId;
    private String title;
    private String metaDescription;
    private String metaKeywords;
    private String ogTitle;
    private String ogDescription;
    private String ogImage;
    private String twitterCard;
    private String canonicalUrl;
    private JsonNode structuredData;
    private String contentHtml;
    private String status;
    private Instant publishedAt;
    private Instant createdAt;
    private Instant updatedAt;
}
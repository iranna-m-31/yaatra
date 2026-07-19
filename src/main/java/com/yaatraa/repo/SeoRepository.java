package com.yaatraa.repo;

import static generated.jooq.tables.SitemapUrls.SITEMAP_URLS;
import static generated.jooq.tables.SeoPages.SEO_PAGES;

import com.fasterxml.jackson.databind.JsonNode;
import com.yaatraa.model.SeoPage;
import com.yaatraa.model.SitemapUrl;
import generated.jooq.tables.records.SeoPagesRecord;
import generated.jooq.tables.records.SitemapUrlsRecord;
import org.jooq.DSLContext;
import org.jooq.JSONB;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class SeoRepository {

    private final DSLContext dsl;

    public SeoRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    // SEO Pages
    public Optional<SeoPage> findSeoPageBySlug(String slug) {
        return dsl.selectFrom(SEO_PAGES)
            .where(SEO_PAGES.SLUG.eq(slug))
            .fetchOptional(RecordMappers::toSeoPage);
    }

    public List<SeoPage> findSeoPagesByTypeAndRegion(String pageType, String region) {
        return dsl.selectFrom(SEO_PAGES)
            .where(SEO_PAGES.PAGE_TYPE.eq(pageType))
            .and(SEO_PAGES.REGION.eq(region))
            .orderBy(SEO_PAGES.SLUG)
            .fetch(RecordMappers::toSeoPage);
    }

    public List<SeoPage> findSeoPagesByStatus(String status) {
        return dsl.selectFrom(SEO_PAGES)
            .where(SEO_PAGES.STATUS.eq(status))
            .orderBy(SEO_PAGES.CREATED_AT.desc())
            .fetch(RecordMappers::toSeoPage);
    }

    public SeoPage saveSeoPage(SeoPage page) {
        SeoPagesRecord record = dsl.newRecord(SEO_PAGES);
        record.setId(page.getId() != null ? page.getId() : UUID.randomUUID().toString());
        record.setSlug(page.getSlug());
        record.setPageType(page.getPageType());
        record.setRegion(page.getRegion());
        record.setPlaceId(page.getPlaceId());
        record.setTitle(page.getTitle());
        record.setMetaDescription(page.getMetaDescription());
        record.setMetaKeywords(page.getMetaKeywords());
        record.setOgTitle(page.getOgTitle());
        record.setOgDescription(page.getOgDescription());
        record.setOgImage(page.getOgImage());
        record.setTwitterCard(page.getTwitterCard());
        record.setCanonicalUrl(page.getCanonicalUrl());
        record.setStructuredData(page.getStructuredData() != null ? JSONB.valueOf(page.getStructuredData().toString()) : null);
        record.setContentHtml(page.getContentHtml());
        record.setStatus(page.getStatus() != null ? page.getStatus() : "DRAFT");
        record.setPublishedAt(page.getPublishedAt() != null ? OffsetDateTime.ofInstant(page.getPublishedAt(), ZoneOffset.UTC) : null);
        record.insert();
        return findSeoPageBySlug(record.getSlug()).orElseThrow();
    }

    public SeoPage updateSeoPage(SeoPage page) {
        int updated = dsl.update(SEO_PAGES)
            .set(SEO_PAGES.SLUG, page.getSlug())
            .set(SEO_PAGES.PAGE_TYPE, page.getPageType())
            .set(SEO_PAGES.REGION, page.getRegion())
            .set(SEO_PAGES.PLACE_ID, page.getPlaceId())
            .set(SEO_PAGES.TITLE, page.getTitle())
            .set(SEO_PAGES.META_DESCRIPTION, page.getMetaDescription())
            .set(SEO_PAGES.META_KEYWORDS, page.getMetaKeywords())
            .set(SEO_PAGES.OG_TITLE, page.getOgTitle())
            .set(SEO_PAGES.OG_DESCRIPTION, page.getOgDescription())
            .set(SEO_PAGES.OG_IMAGE, page.getOgImage())
            .set(SEO_PAGES.TWITTER_CARD, page.getTwitterCard())
            .set(SEO_PAGES.CANONICAL_URL, page.getCanonicalUrl())
            .set(SEO_PAGES.STRUCTURED_DATA, page.getStructuredData() != null ? JSONB.valueOf(page.getStructuredData().toString()) : null)
            .set(SEO_PAGES.CONTENT_HTML, page.getContentHtml())
            .set(SEO_PAGES.STATUS, page.getStatus())
            .set(SEO_PAGES.PUBLISHED_AT, page.getPublishedAt() != null ? OffsetDateTime.ofInstant(page.getPublishedAt(), ZoneOffset.UTC) : null)
            .set(SEO_PAGES.UPDATED_AT, OffsetDateTime.now())
            .where(SEO_PAGES.ID.eq(page.getId()))
            .execute();
        if (updated == 0) {
            throw new IllegalArgumentException("SEO page not found: " + page.getId());
        }
        return findSeoPageBySlug(page.getSlug()).orElseThrow();
    }

    // Sitemap URLs
    public List<SitemapUrl> findAllSitemapUrls() {
        return dsl.selectFrom(SITEMAP_URLS)
            .where(SITEMAP_URLS.INCLUDE_IN_SITEMAP.isTrue())
            .orderBy(SITEMAP_URLS.URL)
            .fetch(RecordMappers::toSitemapUrl);
    }

    public SitemapUrl saveSitemapUrl(SitemapUrl sitemapUrl) {
        SitemapUrlsRecord record = dsl.newRecord(SITEMAP_URLS);
        record.setId(sitemapUrl.getId() != null ? sitemapUrl.getId() : UUID.randomUUID().toString());
        record.setUrl(sitemapUrl.getUrl());
        record.setChangeFreq(sitemapUrl.getChangeFreq() != null ? sitemapUrl.getChangeFreq() : "weekly");
        record.setPriority(sitemapUrl.getPriority() != null ? sitemapUrl.getPriority() : new java.math.BigDecimal("0.5"));
        record.setLastModified(sitemapUrl.getLastModified() != null ? OffsetDateTime.ofInstant(sitemapUrl.getLastModified(), ZoneOffset.UTC) : null);
        record.setIncludeInSitemap(sitemapUrl.getIncludeInSitemap() != null ? sitemapUrl.getIncludeInSitemap() : true);
        record.insert();
        return findSitemapUrlByUrl(record.getUrl()).orElseThrow();
    }

    private Optional<SitemapUrl> findSitemapUrlByUrl(String url) {
        return dsl.selectFrom(SITEMAP_URLS)
            .where(SITEMAP_URLS.URL.eq(url))
            .fetchOptional(RecordMappers::toSitemapUrl);
    }
}
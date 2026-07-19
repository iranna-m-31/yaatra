package com.yaatraa.controller;

import com.yaatraa.model.SeoPage;
import com.yaatraa.model.SitemapUrl;
import com.yaatraa.service.SeoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seo")
@RequiredArgsConstructor
@Tag(name = "SEO", description = "SEO page management and sitemap generation")
public class SeoController {

    private final SeoService seoService;

    @GetMapping("/pages/{slug}")
    @Operation(summary = "Get SEO page by slug")
    public ResponseEntity<SeoPage> getSeoPage(@PathVariable String slug) {
        return seoService.getSeoPageBySlug(slug)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/pages")
    @Operation(summary = "Get SEO pages by type and region")
    public ResponseEntity<List<SeoPage>> getSeoPages(
            @RequestParam String pageType,
            @RequestParam String region) {
        return ResponseEntity.ok(seoService.getSeoPagesByTypeAndRegion(pageType, region));
    }

    @GetMapping("/pages/status/{status}")
    @Operation(summary = "Get SEO pages by status")
    public ResponseEntity<List<SeoPage>> getSeoPagesByStatus(@PathVariable String status) {
        return ResponseEntity.ok(seoService.getSeoPagesByStatus(status));
    }

    @PostMapping("/pages")
    @Operation(summary = "Create new SEO page")
    public ResponseEntity<SeoPage> createSeoPage(@Valid @RequestBody SeoPage page) {
        SeoPage saved = seoService.saveSeoPage(page);
        return ResponseEntity.status(201).body(saved);
    }

    @PutMapping("/pages/{id}")
    @Operation(summary = "Update SEO page")
    public ResponseEntity<SeoPage> updateSeoPage(
            @PathVariable String id,
            @Valid @RequestBody SeoPage page) {
        page.setId(id);
        SeoPage updated = seoService.updateSeoPage(page);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/sitemap")
    @Operation(summary = "Get all sitemap URLs")
    public ResponseEntity<List<SitemapUrl>> getSitemapUrls() {
        return ResponseEntity.ok(seoService.getAllSitemapUrls());
    }

    @PostMapping("/sitemap")
    @Operation(summary = "Add URL to sitemap")
    public ResponseEntity<SitemapUrl> addSitemapUrl(@Valid @RequestBody SitemapUrl sitemapUrl) {
        SitemapUrl saved = seoService.saveSitemapUrl(sitemapUrl);
        return ResponseEntity.status(201).body(saved);
    }
}
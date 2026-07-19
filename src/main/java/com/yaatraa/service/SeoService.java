package com.yaatraa.service;

import com.yaatraa.model.SeoPage;
import com.yaatraa.model.SitemapUrl;
import com.yaatraa.repo.SeoRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeoService {

    private final SeoRepository repository;

    public Optional<SeoPage> getSeoPageBySlug(String slug) {
        return repository.findSeoPageBySlug(slug);
    }

    public List<SeoPage> getSeoPagesByTypeAndRegion(String pageType, String region) {
        return repository.findSeoPagesByTypeAndRegion(pageType, region);
    }

    public List<SeoPage> getSeoPagesByStatus(String status) {
        return repository.findSeoPagesByStatus(status);
    }

    @Transactional
    public SeoPage saveSeoPage(SeoPage page) {
        return repository.saveSeoPage(page);
    }

    @Transactional
    public SeoPage updateSeoPage(SeoPage page) {
        return repository.updateSeoPage(page);
    }

    public List<SitemapUrl> getAllSitemapUrls() {
        return repository.findAllSitemapUrls();
    }

    @Transactional
    public SitemapUrl saveSitemapUrl(SitemapUrl sitemapUrl) {
        return repository.saveSitemapUrl(sitemapUrl);
    }
}
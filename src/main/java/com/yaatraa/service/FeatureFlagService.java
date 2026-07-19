package com.yaatraa.service;

import com.yaatraa.model.AdminFeatureFlag;
import com.yaatraa.repo.FeatureFlagRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeatureFlagService {

    private final FeatureFlagRepository repository;

    public List<AdminFeatureFlag> getAllFlags() {
        return repository.findAll();
    }

    public Optional<AdminFeatureFlag> getFlagByKey(String flagKey) {
        return repository.findByFlagKey(flagKey);
    }

    public Optional<AdminFeatureFlag> getFlagById(String id) {
        return repository.findById(id);
    }

    @Transactional
    public AdminFeatureFlag createFlag(AdminFeatureFlag flag) {
        if (repository.findByFlagKey(flag.getFlagKey()).isPresent()) {
            throw new IllegalArgumentException("Flag key already exists: " + flag.getFlagKey());
        }
        return repository.save(flag);
    }

    @Transactional
    public AdminFeatureFlag updateFlag(String id, AdminFeatureFlag updatedFlag) {
        Optional<AdminFeatureFlag> existing = repository.findById(id);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Flag not found: " + id);
        }
        // Preserve ID and createdAt
        AdminFeatureFlag toUpdate = updatedFlag.toBuilder()
            .id(id)
            .createdAt(existing.get().getCreatedAt())
            .build();
        return repository.update(toUpdate);
    }

    @Transactional
    public void deleteFlag(String id) {
        repository.deleteById(id);
    }

    public boolean isEnabled(String flagKey) {
        return isEnabled(flagKey, null, null, null);
    }

    public boolean isEnabled(String flagKey, String userId, String userRole, String userRegion) {
        return repository.isEnabled(flagKey, userId, userRole, userRegion);
    }
}
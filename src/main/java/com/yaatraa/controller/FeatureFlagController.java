package com.yaatraa.controller;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.AdminFeatureFlag;
import com.yaatraa.service.FeatureFlagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/feature-flags")
@RequiredArgsConstructor
@Tag(name = "Admin Feature Flags", description = "Feature flag management for platform")
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;

    @GetMapping
    @Operation(summary = "List all feature flags")
    public ResponseEntity<List<AdminFeatureFlag>> listAll(
            @RequestParam(required = false) Boolean enabled) {
        List<AdminFeatureFlag> flags;
        if (Boolean.TRUE.equals(enabled)) {
            flags = featureFlagService.getAllFlags().stream()
                .filter(AdminFeatureFlag::getEnabled)
                .toList();
        } else {
            flags = featureFlagService.getAllFlags();
        }
        return ResponseEntity.ok(flags);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get feature flag by ID")
    public ResponseEntity<AdminFeatureFlag> getById(@PathVariable String id) {
        return featureFlagService.getFlagById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/key/{flagKey}")
    @Operation(summary = "Get feature flag by key")
    public ResponseEntity<AdminFeatureFlag> getByKey(@PathVariable String flagKey) {
        return featureFlagService.getFlagByKey(flagKey)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create new feature flag")
    public ResponseEntity<AdminFeatureFlag> create(@Valid @RequestBody AdminFeatureFlag flag) {
        AdminFeatureFlag created = featureFlagService.createFlag(flag);
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update feature flag")
    public ResponseEntity<AdminFeatureFlag> update(
            @PathVariable String id, @Valid @RequestBody AdminFeatureFlag flag) {
        AdminFeatureFlag updated = featureFlagService.updateFlag(id, flag);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete feature flag")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        featureFlagService.deleteFlag(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check/{flagKey}")
    @Operation(summary = "Check if feature flag is enabled for user")
    public ResponseEntity<Boolean> checkEnabled(
            @PathVariable String flagKey,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String userRole,
            @RequestParam(required = false) String userRegion) {
        boolean enabled = featureFlagService.isEnabled(flagKey, userId, userRole, userRegion);
        return ResponseEntity.ok(enabled);
    }
}
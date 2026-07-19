package com.yaatraa.repo;

import static generated.jooq.tables.AdminFeatureFlags.ADMIN_FEATURE_FLAGS;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.AdminFeatureFlag;
import generated.jooq.tables.records.AdminFeatureFlagsRecord;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class FeatureFlagRepository {

    private final DSLContext dsl;

    public FeatureFlagRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<AdminFeatureFlag> findById(String id) {
        return dsl.selectFrom(ADMIN_FEATURE_FLAGS)
            .where(ADMIN_FEATURE_FLAGS.ID.eq(id))
            .fetchOptional(RecordMappers::toAdminFeatureFlag);
    }

    public Optional<AdminFeatureFlag> findByFlagKey(String flagKey) {
        return dsl.selectFrom(ADMIN_FEATURE_FLAGS)
            .where(ADMIN_FEATURE_FLAGS.FLAG_KEY.eq(flagKey))
            .fetchOptional(RecordMappers::toAdminFeatureFlag);
    }

    public List<AdminFeatureFlag> findAll() {
        return dsl.selectFrom(ADMIN_FEATURE_FLAGS)
            .orderBy(ADMIN_FEATURE_FLAGS.FLAG_KEY)
            .fetch(RecordMappers::toAdminFeatureFlag);
    }

    public List<AdminFeatureFlag> findEnabled() {
        return dsl.selectFrom(ADMIN_FEATURE_FLAGS)
            .where(ADMIN_FEATURE_FLAGS.ENABLED.isTrue())
            .orderBy(ADMIN_FEATURE_FLAGS.FLAG_KEY)
            .fetch(RecordMappers::toAdminFeatureFlag);
    }

    public AdminFeatureFlag save(AdminFeatureFlag flag) {
        AdminFeatureFlagsRecord record = dsl.newRecord(ADMIN_FEATURE_FLAGS);
        record.setId(flag.getId() != null ? flag.getId() : UUID.randomUUID().toString());
        record.setFlagKey(flag.getFlagKey());
        record.setDescription(flag.getDescription());
        record.setEnabled(flag.getEnabled() != null ? flag.getEnabled() : false);
        record.setRolloutPercentage(flag.getRolloutPercentage() != null ? flag.getRolloutPercentage() : 0);
        record.setTargetRoles(flag.getTargetRoles());
        record.setTargetRegions(flag.getTargetRegions());
        record.insert();
        return flag.toBuilder()
            .id(record.getId())
            .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
            .updatedAt(record.getUpdatedAt() != null ? record.getUpdatedAt().toInstant() : null)
            .build();
    }

    public AdminFeatureFlag update(AdminFeatureFlag flag) {
        int updated = dsl.update(ADMIN_FEATURE_FLAGS)
            .set(ADMIN_FEATURE_FLAGS.FLAG_KEY, flag.getFlagKey())
            .set(ADMIN_FEATURE_FLAGS.DESCRIPTION, flag.getDescription())
            .set(ADMIN_FEATURE_FLAGS.ENABLED, flag.getEnabled())
            .set(ADMIN_FEATURE_FLAGS.ROLLOUT_PERCENTAGE, flag.getRolloutPercentage())
            .set(ADMIN_FEATURE_FLAGS.TARGET_ROLES, flag.getTargetRoles())
            .set(ADMIN_FEATURE_FLAGS.TARGET_REGIONS, flag.getTargetRegions())
            .set(ADMIN_FEATURE_FLAGS.UPDATED_AT, java.time.OffsetDateTime.now())
            .where(ADMIN_FEATURE_FLAGS.ID.eq(flag.getId()))
            .execute();
        if (updated == 0) {
            throw new IllegalArgumentException("Feature flag not found: " + flag.getId());
        }
        return findById(flag.getId()).orElseThrow();
    }

    public void deleteById(String id) {
        dsl.deleteFrom(ADMIN_FEATURE_FLAGS)
            .where(ADMIN_FEATURE_FLAGS.ID.eq(id))
            .execute();
    }

    public boolean isEnabled(String flagKey, String userId, String userRole, String userRegion) {
        Optional<AdminFeatureFlag> flagOpt = findByFlagKey(flagKey);
        if (flagOpt.isEmpty()) {
            return false;
        }
        AdminFeatureFlag flag = flagOpt.get();
        if (!flag.getEnabled()) {
            return false;
        }
        // Check rollout percentage
        if (flag.getRolloutPercentage() != null && flag.getRolloutPercentage() < 100 && userId != null) {
            int hash = Math.abs(flagKey.hashCode() ^ userId.hashCode());
            if (hash % 100 >= flag.getRolloutPercentage()) {
                return false;
            }
        }
        // Check target roles
        if (flag.getTargetRoles() != null && !flag.getTargetRoles().isBlank() && userRole != null) {
            String[] roles = flag.getTargetRoles().split(",");
            boolean roleMatch = false;
            for (String role : roles) {
                if (role.trim().equalsIgnoreCase(userRole)) {
                    roleMatch = true;
                    break;
                }
            }
            if (!roleMatch) {
                return false;
            }
        }
        // Check target regions
        if (flag.getTargetRegions() != null && !flag.getTargetRegions().isBlank() && userRegion != null) {
            String[] regions = flag.getTargetRegions().split(",");
            boolean regionMatch = false;
            for (String region : regions) {
                if (region.trim().equalsIgnoreCase(userRegion)) {
                    regionMatch = true;
                    break;
                }
            }
            if (!regionMatch) {
                return false;
            }
        }
        return true;
    }
}
package com.yaatraa.service;

import com.yaatraa.model.LoyaltyTransaction;
import com.yaatraa.model.LoyaltyWallet;
import com.yaatraa.model.Referral;
import com.yaatraa.repo.ReferralLoyaltyRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferralLoyaltyService {

    private final ReferralLoyaltyRepository repository;

    public Optional<Referral> getReferralById(String id) {
        return repository.findReferralById(id);
    }

    public Optional<Referral> getReferralByCode(String code) {
        return repository.findReferralByCode(code);
    }

    public List<Referral> getReferralsByReferrerId(String referrerId) {
        return repository.findReferralsByReferrerId(referrerId);
    }

    public List<Referral> getPendingReferralsByReferrerId(String referrerId) {
        return repository.findPendingReferralsByReferrerId(referrerId);
    }

    @Transactional
    public Referral createReferral(String referrerId) {
        String code = generateReferralCode(referrerId);
        Referral referral = Referral.builder()
            .id(UUID.randomUUID().toString())
            .referrerId(referrerId)
            .referralCode(code)
            .status("PENDING")
            .rewardCredits(BigDecimal.valueOf(500)) // 500 credits reward
            .createdAt(Instant.now())
            .build();
        return repository.saveReferral(referral);
    }

    private String generateReferralCode(String referrerId) {
        String base = referrerId.substring(0, Math.min(6, referrerId.length())).toUpperCase();
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "YAAT-" + base + "-" + suffix;
    }

    @Transactional
    public Referral completeReferral(String referralCode, String referredId, String bookingId) {
        Optional<Referral> referralOpt = repository.findReferralByCode(referralCode);
        if (referralOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid referral code: " + referralCode);
        }
        Referral referral = referralOpt.get();
        if (!"PENDING".equals(referral.getStatus())) {
            throw new IllegalStateException("Referral already used or expired");
        }
        referral.setRefereeId(referredId);
        referral.setStatus("COMPLETED");
        referral.setCompletedAt(Instant.now());
        referral.setRefereeFirstBookingId(bookingId);
        return repository.updateReferral(referral);
    }

    // Loyalty Wallet methods
    public Optional<LoyaltyWallet> getWalletByUserId(String userId) {
        return repository.findWalletByUserId(userId);
    }

    @Transactional
    public LoyaltyWallet getOrCreateWallet(String userId) {
        return repository.findWalletByUserId(userId)
            .orElseGet(() -> {
                LoyaltyWallet wallet = LoyaltyWallet.builder()
                    .userId(userId)
                    .creditsBalance(0)
                    .tier("BRONZE")
                    .lifetimeCreditsEarned(0)
                    .lifetimeCreditsSpent(0)
                    .totalBookings(0)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .build();
                return repository.saveWallet(wallet);
            });
    }

    @Transactional
    public LoyaltyWallet addCredits(String userId, int amount, String type, String description, String referenceId, String referenceType) {
        LoyaltyWallet wallet = getOrCreateWallet(userId);
        int newBalance = (wallet.getCreditsBalance() != null ? wallet.getCreditsBalance() : 0) + amount;
        wallet.setCreditsBalance(newBalance);
        wallet.setLifetimeCreditsEarned((wallet.getLifetimeCreditsEarned() != null ? wallet.getLifetimeCreditsEarned() : 0) + amount);
        wallet.setUpdatedAt(Instant.now());
        LoyaltyWallet updated = repository.updateWallet(wallet);

        // Record transaction
        LoyaltyTransaction transaction = LoyaltyTransaction.builder()
            .id(UUID.randomUUID().toString())
            .userId(userId)
            .type(type)
            .amount(amount)
            .balanceAfter(newBalance)
            .description(description)
            .referenceId(referenceId)
            .referenceType(referenceType)
            .createdAt(Instant.now())
            .build();
        repository.saveTransaction(transaction);

        // Check for tier upgrade
        checkTierUpgrade(updated);
        return updated;
    }

    @Transactional
    public LoyaltyWallet spendCredits(String userId, int amount, String type, String description, String referenceId, String referenceType) {
        LoyaltyWallet wallet = getOrCreateWallet(userId);
        int currentBalance = wallet.getCreditsBalance() != null ? wallet.getCreditsBalance() : 0;
        if (currentBalance < amount) {
            throw new IllegalStateException("Insufficient credits");
        }
        int newBalance = currentBalance - amount;
        wallet.setCreditsBalance(newBalance);
        wallet.setLifetimeCreditsSpent((wallet.getLifetimeCreditsSpent() != null ? wallet.getLifetimeCreditsSpent() : 0) + amount);
        wallet.setUpdatedAt(Instant.now());
        LoyaltyWallet updated = repository.updateWallet(wallet);

        // Record transaction
        LoyaltyTransaction transaction = LoyaltyTransaction.builder()
            .id(UUID.randomUUID().toString())
            .userId(userId)
            .type(type)
            .amount(-amount)
            .balanceAfter(newBalance)
            .description(description)
            .referenceId(referenceId)
            .referenceType(referenceType)
            .createdAt(Instant.now())
            .build();
        repository.saveTransaction(transaction);

        return updated;
    }

    private void checkTierUpgrade(LoyaltyWallet wallet) {
        int lifetimeEarned = wallet.getLifetimeCreditsEarned() != null ? wallet.getLifetimeCreditsEarned() : 0;
        String newTier = "BRONZE";
        if (lifetimeEarned >= 5000) newTier = "PLATINUM";
        else if (lifetimeEarned >= 2000) newTier = "GOLD";
        else if (lifetimeEarned >= 500) newTier = "SILVER";

        String currentTier = wallet.getTier() != null ? wallet.getTier() : "BRONZE";
        if (getTierLevel(newTier) > getTierLevel(currentTier)) {
            wallet.setTier(newTier);
            repository.updateWallet(wallet);
        }
    }

    private int getTierLevel(String tier) {
        return switch (tier) {
            case "PLATINUM" -> 4;
            case "GOLD" -> 3;
            case "SILVER" -> 2;
            default -> 1; // BRONZE
        };
    }

    public List<LoyaltyTransaction> getTransactionsByUserId(String userId) {
        return repository.findTransactionsByUserId(userId);
    }
}
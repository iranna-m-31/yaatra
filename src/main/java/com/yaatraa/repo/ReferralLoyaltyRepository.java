package com.yaatraa.repo;

import static generated.jooq.tables.LoyaltyTransactions.LOYALTY_TRANSACTIONS;
import static generated.jooq.tables.LoyaltyWallets.LOYALTY_WALLETS;
import static generated.jooq.tables.Referrals.REFERRALS;

import com.yaatraa.model.LoyaltyTransaction;
import com.yaatraa.model.LoyaltyWallet;
import com.yaatraa.model.Referral;
import generated.jooq.tables.records.LoyaltyTransactionsRecord;
import generated.jooq.tables.records.LoyaltyWalletsRecord;
import generated.jooq.tables.records.ReferralsRecord;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class ReferralLoyaltyRepository {

    private final DSLContext dsl;

    public ReferralLoyaltyRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    // Referral methods
    public Optional<Referral> findReferralById(String id) {
        return dsl.selectFrom(REFERRALS)
            .where(REFERRALS.ID.eq(id))
            .fetchOptional(RecordMappers::toReferral);
    }

    public Optional<Referral> findReferralByCode(String code) {
        return dsl.selectFrom(REFERRALS)
            .where(REFERRALS.REFERRAL_CODE.eq(code))
            .fetchOptional(RecordMappers::toReferral);
    }

    public List<Referral> findReferralsByReferrerId(String referrerId) {
        return dsl.selectFrom(REFERRALS)
            .where(REFERRALS.REFERRER_ID.eq(referrerId))
            .orderBy(REFERRALS.CREATED_AT.desc())
            .fetch(RecordMappers::toReferral);
    }

    public List<Referral> findPendingReferralsByReferrerId(String referrerId) {
        return dsl.selectFrom(REFERRALS)
            .where(REFERRALS.REFERRER_ID.eq(referrerId))
            .and(REFERRALS.STATUS.eq("PENDING"))
            .orderBy(REFERRALS.CREATED_AT.desc())
            .fetch(RecordMappers::toReferral);
    }

    public Referral saveReferral(Referral referral) {
        ReferralsRecord record = dsl.newRecord(REFERRALS);
        record.setId(referral.getId() != null ? referral.getId() : UUID.randomUUID().toString());
        record.setReferrerId(referral.getReferrerId());
        record.setRefereeId(referral.getRefereeId());
        record.setReferralCode(referral.getReferralCode());
        record.setStatus(referral.getStatus() != null ? referral.getStatus() : "PENDING");
        record.setRewardCredits(referral.getRewardCredits() != null ? referral.getRewardCredits().intValue() : 0);
        record.insert();
        return findReferralById(record.getId()).orElseThrow();
    }

    public Referral updateReferral(Referral referral) {
        int updated = dsl.update(REFERRALS)
            .set(REFERRALS.REFERRER_ID, referral.getReferrerId())
            .set(REFERRALS.REFEREE_ID, referral.getRefereeId())
            .set(REFERRALS.REFERRAL_CODE, referral.getReferralCode())
            .set(REFERRALS.STATUS, referral.getStatus())
            .set(REFERRALS.REWARD_CREDITS, referral.getRewardCredits() != null ? referral.getRewardCredits().intValue() : 0)
            .set(REFERRALS.REFEREE_FIRST_BOOKING_ID, referral.getRefereeFirstBookingId())
            .set(REFERRALS.COMPLETED_AT, referral.getCompletedAt() != null ? OffsetDateTime.ofInstant(referral.getCompletedAt(), ZoneOffset.UTC) : null)
            .where(REFERRALS.ID.eq(referral.getId()))
            .execute();
        if (updated == 0) {
            throw new IllegalArgumentException("Referral not found: " + referral.getId());
        }
        return findReferralById(referral.getId()).orElseThrow();
    }

    // Loyalty Wallet methods
    public Optional<LoyaltyWallet> findWalletByUserId(String userId) {
        return dsl.selectFrom(LOYALTY_WALLETS)
            .where(LOYALTY_WALLETS.USER_ID.eq(userId))
            .fetchOptional(RecordMappers::toLoyaltyWallet);
    }

    public LoyaltyWallet saveWallet(LoyaltyWallet wallet) {
        LoyaltyWalletsRecord record = dsl.newRecord(LOYALTY_WALLETS);
        record.setUserId(wallet.getUserId());
        record.setCreditsBalance(wallet.getCreditsBalance() != null ? wallet.getCreditsBalance() : 0);
        record.setTier(wallet.getTier());
        record.setLifetimeCreditsEarned(wallet.getLifetimeCreditsEarned() != null ? wallet.getLifetimeCreditsEarned() : 0);
        record.setLifetimeCreditsSpent(0);
        record.setTotalBookings(0);
        record.insert();
        return findWalletByUserId(record.getUserId()).orElseThrow();
    }

    public LoyaltyWallet updateWallet(LoyaltyWallet wallet) {
        int updated = dsl.update(LOYALTY_WALLETS)
            .set(LOYALTY_WALLETS.CREDITS_BALANCE, wallet.getCreditsBalance() != null ? wallet.getCreditsBalance() : 0)
            .set(LOYALTY_WALLETS.TIER, wallet.getTier())
            .set(LOYALTY_WALLETS.LIFETIME_CREDITS_EARNED, wallet.getLifetimeCreditsEarned() != null ? wallet.getLifetimeCreditsEarned() : 0)
            .set(LOYALTY_WALLETS.UPDATED_AT, OffsetDateTime.now())
            .where(LOYALTY_WALLETS.USER_ID.eq(wallet.getUserId()))
            .execute();
        if (updated == 0) {
            throw new IllegalArgumentException("Wallet not found for user: " + wallet.getUserId());
        }
        return findWalletByUserId(wallet.getUserId()).orElseThrow();
    }

    // Loyalty Transaction methods
    public LoyaltyTransaction saveTransaction(LoyaltyTransaction transaction) {
        LoyaltyTransactionsRecord record = dsl.newRecord(LOYALTY_TRANSACTIONS);
        record.setId(transaction.getId() != null ? transaction.getId() : UUID.randomUUID().toString());
        record.setUserId(transaction.getUserId());
        record.setType(transaction.getType());
        record.setAmount(transaction.getAmount());
        record.setBalanceAfter(transaction.getBalanceAfter() != null ? transaction.getBalanceAfter() : 0);
        record.setDescription(transaction.getDescription());
        record.setReferenceId(transaction.getReferenceId());
        record.setReferenceType(transaction.getReferenceType());
        record.insert();
        return findTransactionById(record.getId()).orElseThrow();
    }

    public Optional<LoyaltyTransaction> findTransactionById(String id) {
        return dsl.selectFrom(LOYALTY_TRANSACTIONS)
            .where(LOYALTY_TRANSACTIONS.ID.eq(id))
            .fetchOptional(RecordMappers::toLoyaltyTransaction);
    }

    public List<LoyaltyTransaction> findTransactionsByUserId(String userId) {
        return dsl.selectFrom(LOYALTY_TRANSACTIONS)
            .where(LOYALTY_TRANSACTIONS.USER_ID.eq(userId))
            .orderBy(LOYALTY_TRANSACTIONS.CREATED_AT.desc())
            .fetch(RecordMappers::toLoyaltyTransaction);
    }
}
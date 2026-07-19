package com.yaatraa.controller;

import com.yaatraa.model.LoyaltyTransaction;
import com.yaatraa.model.LoyaltyWallet;
import com.yaatraa.model.Referral;
import com.yaatraa.service.ReferralLoyaltyService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/referral-loyalty")
@RequiredArgsConstructor
@Tag(name = "Referral & Loyalty", description = "Referral program and loyalty wallet management")
public class ReferralLoyaltyController {

    private final ReferralLoyaltyService service;

    // Referral endpoints
    @PostMapping("/referrals")
    @Operation(summary = "Create referral code for user")
    public ResponseEntity<Referral> createReferral(@RequestParam String referrerId) {
        Referral referral = service.createReferral(referrerId);
        return ResponseEntity.status(201).body(referral);
    }

    @GetMapping("/referrals/{id}")
    @Operation(summary = "Get referral by ID")
    public ResponseEntity<Referral> getReferralById(@PathVariable String id) {
        return service.getReferralById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/referrals/code/{code}")
    @Operation(summary = "Get referral by code")
    public ResponseEntity<Referral> getReferralByCode(@PathVariable String code) {
        return service.getReferralByCode(code)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/referrals/user/{referrerId}")
    @Operation(summary = "Get all referrals by referrer")
    public ResponseEntity<List<Referral>> getReferralsByReferrer(@PathVariable String referrerId) {
        return ResponseEntity.ok(service.getReferralsByReferrerId(referrerId));
    }

    @GetMapping("/referrals/user/{referrerId}/pending")
    @Operation(summary = "Get pending referrals by referrer")
    public ResponseEntity<List<Referral>> getPendingReferralsByReferrer(@PathVariable String referrerId) {
        return ResponseEntity.ok(service.getPendingReferralsByReferrerId(referrerId));
    }

    @PostMapping("/referrals/complete")
    @Operation(summary = "Complete referral with referee and booking")
    public ResponseEntity<Referral> completeReferral(
            @RequestParam String referralCode,
            @RequestParam String referredId,
            @RequestParam String bookingId) {
        Referral referral = service.completeReferral(referralCode, referredId, bookingId);
        return ResponseEntity.ok(referral);
    }

    // Loyalty Wallet endpoints
    @GetMapping("/wallet/{userId}")
    @Operation(summary = "Get loyalty wallet for user")
    public ResponseEntity<LoyaltyWallet> getWallet(@PathVariable String userId) {
        return service.getWalletByUserId(userId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/wallet/{userId}/credits/add")
    @Operation(summary = "Add credits to wallet")
    public ResponseEntity<LoyaltyWallet> addCredits(
            @PathVariable String userId,
            @RequestParam int amount,
            @RequestParam String type,
            @RequestParam String description,
            @RequestParam(required = false) String referenceId,
            @RequestParam(required = false) String referenceType) {
        LoyaltyWallet wallet = service.addCredits(userId, amount, type, description, referenceId, referenceType);
        return ResponseEntity.ok(wallet);
    }

    @PostMapping("/wallet/{userId}/credits/spend")
    @Operation(summary = "Spend credits from wallet")
    public ResponseEntity<LoyaltyWallet> spendCredits(
            @PathVariable String userId,
            @RequestParam int amount,
            @RequestParam String type,
            @RequestParam String description,
            @RequestParam(required = false) String referenceId,
            @RequestParam(required = false) String referenceType) {
        try {
            LoyaltyWallet wallet = service.spendCredits(userId, amount, type, description, referenceId, referenceType);
            return ResponseEntity.ok(wallet);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/wallet/{userId}/transactions")
    @Operation(summary = "Get loyalty transactions for user")
    public ResponseEntity<List<LoyaltyTransaction>> getTransactions(@PathVariable String userId) {
        return ResponseEntity.ok(service.getTransactionsByUserId(userId));
    }
}
package com.yaatraa.service;

import com.yaatraa.model.Dispute;
import com.yaatraa.model.DisputeEvidence;
import com.yaatraa.model.DisputeMessage;
import com.yaatraa.repo.DisputeRepository;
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
public class DisputeService {

    private final DisputeRepository repository;

    public List<Dispute> getAllDisputes() {
        return repository.findAll();
    }

    public List<Dispute> getDisputesByStatus(String status) {
        return repository.findByStatus(status);
    }

    public List<Dispute> getDisputesByMediator(String mediatorId) {
        return repository.findByMediatorId(mediatorId);
    }

    public List<Dispute> getOverdueDisputes() {
        return repository.findOverdue();
    }

    public Optional<Dispute> getDisputeById(String id) {
        return repository.findById(id);
    }

    public Optional<Dispute> getDisputeByBookingId(String bookingId) {
        return repository.findByBookingId(bookingId);
    }

    @Transactional
    public Dispute createDispute(Dispute dispute) {
        // Set SLA deadline to 48 hours from now
        Instant slaDeadline = Instant.now().plusSeconds(48 * 60 * 60);
        Dispute toSave = dispute.toBuilder()
            .status("OPEN")
            .slaDeadline(slaDeadline)
            .build();
        return repository.save(toSave);
    }

    @Transactional
    public Dispute assignMediator(String disputeId, String mediatorId) {
        Optional<Dispute> disputeOpt = repository.findById(disputeId);
        if (disputeOpt.isEmpty()) {
            throw new IllegalArgumentException("Dispute not found: " + disputeId);
        }
        Dispute dispute = disputeOpt.get();
        dispute.setMediatorId(mediatorId);
        dispute.setStatus("ASSIGNED");
        return repository.update(dispute);
    }

    @Transactional
    public Dispute updateStatus(String disputeId, String status) {
        Optional<Dispute> disputeOpt = repository.findById(disputeId);
        if (disputeOpt.isEmpty()) {
            throw new IllegalArgumentException("Dispute not found: " + disputeId);
        }
        Dispute dispute = disputeOpt.get();
        dispute.setStatus(status);
        if ("RESOLVED".equals(status) || "CLOSED".equals(status)) {
            dispute.setResolvedAt(Instant.now());
        }
        return repository.update(dispute);
    }

    @Transactional
    public Dispute addResolution(String disputeId, String mediatorId, String resolution, String ruling, java.math.BigDecimal refundAmount) {
        Optional<Dispute> disputeOpt = repository.findById(disputeId);
        if (disputeOpt.isEmpty()) {
            throw new IllegalArgumentException("Dispute not found: " + disputeId);
        }
        Dispute dispute = disputeOpt.get();
        dispute.setMediatorId(mediatorId);
        dispute.setResolution(resolution);
        dispute.setRuling(ruling);
        dispute.setRefundAmount(refundAmount);
        dispute.setStatus("RESOLVED");
        dispute.setResolvedAt(Instant.now());
        return repository.update(dispute);
    }

    @Transactional
    public DisputeEvidence addEvidence(DisputeEvidence evidence) {
        return repository.saveEvidence(evidence);
    }

    public List<DisputeEvidence> getEvidenceByDisputeId(String disputeId) {
        return repository.findEvidenceByDisputeId(disputeId);
    }

    @Transactional
    public DisputeMessage addMessage(DisputeMessage message) {
        return repository.saveMessage(message);
    }

    public List<DisputeMessage> getMessagesByDisputeId(String disputeId) {
        return repository.findMessagesByDisputeId(disputeId);
    }
}
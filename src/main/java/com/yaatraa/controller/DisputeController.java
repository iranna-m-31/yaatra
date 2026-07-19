package com.yaatraa.controller;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.Dispute;
import com.yaatraa.model.DisputeEvidence;
import com.yaatraa.model.DisputeMessage;
import com.yaatraa.service.DisputeService;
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
@RequestMapping("/api/disputes")
@RequiredArgsConstructor
@Tag(name = "Dispute Resolution", description = "Dispute management and resolution workflow")
public class DisputeController {

    private final DisputeService disputeService;

    @GetMapping
    @Operation(summary = "List all disputes")
    public ResponseEntity<List<Dispute>> listAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String mediatorId) {
        List<Dispute> disputes;
        if (status != null) {
            disputes = disputeService.getDisputesByStatus(status);
        } else if (mediatorId != null) {
            disputes = disputeService.getDisputesByMediator(mediatorId);
        } else {
            disputes = disputeService.getAllDisputes();
        }
        return ResponseEntity.ok(disputes);
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue disputes (SLA breached)")
    public ResponseEntity<List<Dispute>> getOverdue() {
        return ResponseEntity.ok(disputeService.getOverdueDisputes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get dispute by ID")
    public ResponseEntity<Dispute> getById(@PathVariable String id) {
        return disputeService.getDisputeById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Get dispute by booking ID")
    public ResponseEntity<Dispute> getByBookingId(@PathVariable String bookingId) {
        return disputeService.getDisputeByBookingId(bookingId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create new dispute")
    public ResponseEntity<Dispute> create(@Valid @RequestBody Dispute dispute) {
        Dispute created = disputeService.createDispute(dispute);
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/{id}/assign-mediator")
    @Operation(summary = "Assign mediator to dispute")
    public ResponseEntity<Dispute> assignMediator(
            @PathVariable String id,
            @RequestParam String mediatorId) {
        Dispute updated = disputeService.assignMediator(id, mediatorId);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update dispute status")
    public ResponseEntity<Dispute> updateStatus(
            @PathVariable String id,
            @RequestParam String status) {
        Dispute updated = disputeService.updateStatus(id, status);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/resolve")
    @Operation(summary = "Resolve dispute with ruling")
    public ResponseEntity<Dispute> resolve(
            @PathVariable String id,
            @RequestParam String mediatorId,
            @RequestParam String resolution,
            @RequestParam String ruling,
            @RequestParam(required = false) java.math.BigDecimal refundAmount) {
        Dispute resolved = disputeService.addResolution(id, mediatorId, resolution, ruling, refundAmount);
        return ResponseEntity.ok(resolved);
    }

    @GetMapping("/{id}/evidence")
    @Operation(summary = "Get evidence for dispute")
    public ResponseEntity<List<DisputeEvidence>> getEvidence(@PathVariable String id) {
        return ResponseEntity.ok(disputeService.getEvidenceByDisputeId(id));
    }

    @PostMapping("/{id}/evidence")
    @Operation(summary = "Add evidence to dispute")
    public ResponseEntity<DisputeEvidence> addEvidence(
            @PathVariable String id,
            @Valid @RequestBody DisputeEvidence evidence) {
        evidence.setDisputeId(id);
        DisputeEvidence saved = disputeService.addEvidence(evidence);
        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping("/{id}/messages")
    @Operation(summary = "Get messages for dispute")
    public ResponseEntity<List<DisputeMessage>> getMessages(@PathVariable String id) {
        return ResponseEntity.ok(disputeService.getMessagesByDisputeId(id));
    }

    @PostMapping("/{id}/messages")
    @Operation(summary = "Add message to dispute")
    public ResponseEntity<DisputeMessage> addMessage(
            @PathVariable String id,
            @Valid @RequestBody DisputeMessage message) {
        message.setDisputeId(id);
        DisputeMessage saved = disputeService.addMessage(message);
        return ResponseEntity.status(201).body(saved);
    }
}
package com.yaatraa.repo;

import static generated.jooq.tables.DisputeEvidence.DISPUTE_EVIDENCE;
import static generated.jooq.tables.DisputeMessages.DISPUTE_MESSAGES;
import static generated.jooq.tables.Disputes.DISPUTES;

import com.yaatraa.model.Dispute;
import com.yaatraa.model.DisputeEvidence;
import com.yaatraa.model.DisputeMessage;
import generated.jooq.tables.records.DisputeEvidenceRecord;
import generated.jooq.tables.records.DisputeMessagesRecord;
import generated.jooq.tables.records.DisputesRecord;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class DisputeRepository {

    private final DSLContext dsl;

    public DisputeRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<Dispute> findById(String id) {
        return dsl.selectFrom(DISPUTES)
            .where(DISPUTES.ID.eq(id))
            .fetchOptional(RecordMappers::toDispute);
    }

    public List<Dispute> findAll() {
        return dsl.selectFrom(DISPUTES)
            .orderBy(DISPUTES.CREATED_AT.desc())
            .fetch(RecordMappers::toDispute);
    }

    public Optional<Dispute> findByBookingId(String bookingId) {
        return dsl.selectFrom(DISPUTES)
            .where(DISPUTES.BOOKING_ID.eq(bookingId))
            .fetchOptional(RecordMappers::toDispute);
    }

    public List<Dispute> findByStatus(String status) {
        return dsl.selectFrom(DISPUTES)
            .where(DISPUTES.STATUS.eq(status))
            .orderBy(DISPUTES.SLA_DEADLINE.asc())
            .fetch(RecordMappers::toDispute);
    }

    public List<Dispute> findByMediatorId(String mediatorId) {
        return dsl.selectFrom(DISPUTES)
            .where(DISPUTES.MEDIATOR_ID.eq(mediatorId))
            .orderBy(DISPUTES.SLA_DEADLINE.asc())
            .fetch(RecordMappers::toDispute);
    }

    public List<Dispute> findOverdue() {
        return dsl.selectFrom(DISPUTES)
            .where(DISPUTES.STATUS.in("OPEN", "IN_PROGRESS"))
            .and(DISPUTES.SLA_DEADLINE.lt(java.time.OffsetDateTime.now()))
            .orderBy(DISPUTES.SLA_DEADLINE.asc())
            .fetch(RecordMappers::toDispute);
    }

    public Dispute save(Dispute dispute) {
        DisputesRecord record = dsl.newRecord(DISPUTES);
        record.setId(dispute.getId() != null ? dispute.getId() : UUID.randomUUID().toString());
        record.setBookingId(dispute.getBookingId());
        record.setInitiatedBy(dispute.getInitiatedBy());
        record.setInitiatedByRole(dispute.getInitiatedByRole());
        record.setReason(dispute.getReason());
        record.setDescription(dispute.getDescription());
        record.setStatus(dispute.getStatus() != null ? dispute.getStatus() : "OPEN");
        record.setMediatorId(dispute.getMediatorId());
        record.setResolution(dispute.getResolution());
        record.setRuling(dispute.getRuling());
        record.setRefundAmount(dispute.getRefundAmount());
        record.setSlaDeadline(dispute.getSlaDeadline() != null ? java.time.OffsetDateTime.ofInstant(dispute.getSlaDeadline(), java.time.ZoneOffset.UTC) : null);
        record.insert();
        return findById(record.getId()).orElseThrow();
    }

    public Dispute update(Dispute dispute) {
        int updated = dsl.update(DISPUTES)
            .set(DISPUTES.BOOKING_ID, dispute.getBookingId())
            .set(DISPUTES.INITIATED_BY, dispute.getInitiatedBy())
            .set(DISPUTES.INITIATED_BY_ROLE, dispute.getInitiatedByRole())
            .set(DISPUTES.REASON, dispute.getReason())
            .set(DISPUTES.DESCRIPTION, dispute.getDescription())
            .set(DISPUTES.STATUS, dispute.getStatus())
            .set(DISPUTES.MEDIATOR_ID, dispute.getMediatorId())
            .set(DISPUTES.RESOLUTION, dispute.getResolution())
            .set(DISPUTES.RULING, dispute.getRuling())
            .set(DISPUTES.REFUND_AMOUNT, dispute.getRefundAmount())
            .set(DISPUTES.SLA_DEADLINE, dispute.getSlaDeadline() != null ? java.time.OffsetDateTime.ofInstant(dispute.getSlaDeadline(), java.time.ZoneOffset.UTC) : null)
            .set(DISPUTES.UPDATED_AT, java.time.OffsetDateTime.now())
            .set(DISPUTES.RESOLVED_AT, dispute.getResolvedAt() != null ? java.time.OffsetDateTime.ofInstant(dispute.getResolvedAt(), java.time.ZoneOffset.UTC) : null)
            .where(DISPUTES.ID.eq(dispute.getId()))
            .execute();
        if (updated == 0) {
            throw new IllegalArgumentException("Dispute not found: " + dispute.getId());
        }
        return findById(dispute.getId()).orElseThrow();
    }

    public void deleteById(String id) {
        dsl.deleteFrom(DISPUTES)
            .where(DISPUTES.ID.eq(id))
            .execute();
    }

    public DisputeEvidence saveEvidence(DisputeEvidence evidence) {
        DisputeEvidenceRecord record = dsl.newRecord(DISPUTE_EVIDENCE);
        record.setId(evidence.getId() != null ? evidence.getId() : UUID.randomUUID().toString());
        record.setDisputeId(evidence.getDisputeId());
        record.setUploadedBy(evidence.getUploadedBy());
        record.setFileUrl(evidence.getFileUrl());
        record.setFileType(evidence.getFileType());
        record.setDescription(evidence.getDescription());
        record.insert();
        return evidence.toBuilder()
            .id(record.getId())
            .uploadedAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
            .build();
    }

    public List<DisputeEvidence> findEvidenceByDisputeId(String disputeId) {
        return dsl.selectFrom(DISPUTE_EVIDENCE)
            .where(DISPUTE_EVIDENCE.DISPUTE_ID.eq(disputeId))
            .orderBy(DISPUTE_EVIDENCE.CREATED_AT.desc())
            .fetch(RecordMappers::toDisputeEvidence);
    }

    public DisputeMessage saveMessage(DisputeMessage message) {
        DisputeMessagesRecord record = dsl.newRecord(DISPUTE_MESSAGES);
        record.setId(message.getId() != null ? message.getId() : UUID.randomUUID().toString());
        record.setDisputeId(message.getDisputeId());
        record.setSenderId(message.getSenderId());
        record.setSenderRole(message.getSenderRole());
        record.setContent(message.getContent());
        record.insert();
        return message.toBuilder()
            .id(record.getId())
            .createdAt(record.getCreatedAt() != null ? record.getCreatedAt().toInstant() : null)
            .build();
    }

    public List<DisputeMessage> findMessagesByDisputeId(String disputeId) {
        return dsl.selectFrom(DISPUTE_MESSAGES)
            .where(DISPUTE_MESSAGES.DISPUTE_ID.eq(disputeId))
            .orderBy(DISPUTE_MESSAGES.CREATED_AT.asc())
            .fetch(RecordMappers::toDisputeMessage);
    }
}
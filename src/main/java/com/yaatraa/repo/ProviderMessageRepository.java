package com.yaatraa.repo;

import static generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES;

import com.jsonapi.openapi.context.Pagination;
import com.yaatraa.model.ProviderMessage;
import generated.jooq.tables.records.ProviderMessagesRecord;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
public class ProviderMessageRepository {

    private final DSLContext dsl;

    public ProviderMessageRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<ProviderMessage> findById(String id) {
        return dsl.selectFrom(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES)
            .where(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.ID.eq(id))
            .fetchOptional(RecordMappers::toProviderMessage);
    }

    public List<ProviderMessage> findByBookingId(String bookingId) {
        return dsl.selectFrom(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES)
            .where(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.BOOKING_ID.eq(bookingId))
            .orderBy(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.TIMESTAMP.asc())
            .fetch(RecordMappers::toProviderMessage);
    }

    public List<ProviderMessage> findByRecipientId(String recipientId, boolean unreadOnly) {
        var query = dsl.selectFrom(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES)
            .where(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.RECIPIENT_ID.eq(recipientId));

        if (unreadOnly) {
            query = query.and(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.READ.isFalse());
        }

        return query.orderBy(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.TIMESTAMP.desc())
            .fetch(RecordMappers::toProviderMessage);
    }

    public List<ProviderMessage> findBySenderId(String senderId) {
        return dsl.selectFrom(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES)
            .where(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.SENDER_ID.eq(senderId))
            .orderBy(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.TIMESTAMP.desc())
            .fetch(RecordMappers::toProviderMessage);
    }

    public ProviderMessage save(ProviderMessage message) {
        generated.jooq.tables.records.ProviderMessagesRecord record = dsl.newRecord(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES);
        record.setId(message.getId());
        record.setBookingId(message.getBookingId());
        record.setSenderId(message.getSenderId());
        record.setSenderRole(message.getSenderRole());
        record.setRecipientId(message.getRecipientId());
        record.setRecipientRole(message.getRecipientRole());
        record.setContent(message.getContent());
        record.setTimestamp(message.getTimestamp() != null ? OffsetDateTime.ofInstant(message.getTimestamp(), ZoneOffset.UTC) : null);
        record.setRead(message.getRead());
        record.insert();
        return message;
    }

    public void markAsRead(String messageId) {
        dsl.update(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES)
            .set(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.READ, true)
            .where(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.ID.eq(messageId))
            .execute();
    }

    public int countUnreadByRecipient(String recipientId) {
        return dsl.fetchCount(
            dsl.selectFrom(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES)
                .where(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.RECIPIENT_ID.eq(recipientId))
                .and(generated.jooq.tables.ProviderMessages.PROVIDER_MESSAGES.READ.isFalse())
        );
    }
}
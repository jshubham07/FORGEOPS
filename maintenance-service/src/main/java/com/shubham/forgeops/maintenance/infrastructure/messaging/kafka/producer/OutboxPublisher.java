package com.shubham.forgeops.maintenance.infrastructure.messaging.kafka.producer;

import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.OutboxMessageJpaEntity;
import com.shubham.forgeops.maintenance.infrastructure.persistence.repository.OutboxJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher
{
    private static final Logger logger = LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxJpaRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final Clock clock;
    public OutboxPublisher(OutboxJpaRepository outbox, KafkaTemplate<String, String> kafka, Clock clock)
    {
        this.outbox = outbox;
        this.kafka = kafka;
        this.clock = clock;
    }
    @Scheduled(fixedDelayString = "${forgeops.kafka.outbox-poll-ms:1000}")
    @Transactional
    public void publishDue()
    {
        for (OutboxMessageJpaEntity message : outbox.findDue(clock.instant(), org.springframework.data.domain.PageRequest.of(0, 100))) publish(message);
    }
    private void publish(OutboxMessageJpaEntity message)
    {
        try
        {
            kafka.send(message.getTopic(), message.getAggregateId().toString(), message.getPayload()).get(10, TimeUnit.SECONDS);
            message.markPublished(clock.instant());
        }
        catch (Exception exception)
        {
            message.recordFailure(clock.instant(), exception.getClass().getSimpleName());
            logger.warn("Outbox delivery deferred: eventId={}, topic={}, failure={}", message.getEventId(),
                    message.getTopic(), exception.getClass().getSimpleName());
        }
    }
}

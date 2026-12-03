package com.shubham.forgeops.auth.infrastructure.messaging.kafka.producer;

import com.shubham.forgeops.auth.infrastructure.persistence.entity.OutboxMessageJpaEntity;
import com.shubham.forgeops.auth.infrastructure.persistence.repository.OutboxJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;

import java.time.Clock;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher
{

    private static final Logger LOGGER = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxJpaRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final Clock clock;

    public OutboxPublisher(OutboxJpaRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate, Clock clock)
    {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${forgeops.kafka.outbox-poll-ms:2000}")
    @Transactional
    public void publishPendingMessages()
    {
        for (OutboxMessageJpaEntity message : outboxRepository.findDue(clock.instant(), PageRequest.of(0, 100)))
        {
            try
            {
                kafkaTemplate.send(message.getTopic(), message.getAggregateId().toString(), message.getPayload())
                        .get(15, TimeUnit.SECONDS);
                message.markPublished(clock.instant());
            }
            catch (InterruptedException exception)
            {
                Thread.currentThread().interrupt();
                return;
            }
            catch (Exception exception)
            {
                message.markFailed(clock.instant(), exception.getClass().getSimpleName());
                LOGGER.warn("Outbox publish failed for event {} on topic {} (attempt {}).",
                        message.getEventId(), message.getTopic(), message.getAttempts());
            }
        }
    }

}

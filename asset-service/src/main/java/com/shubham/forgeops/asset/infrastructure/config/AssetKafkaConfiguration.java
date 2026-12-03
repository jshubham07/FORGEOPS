package com.shubham.forgeops.asset.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableKafka
public class AssetKafkaConfiguration
{
    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> template)
    {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template,
                (record, exception) -> new TopicPartition(record.topic() + ".dlt", 0));
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1_000L, 3L));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(
            ConsumerFactory<String, String> consumerFactory, DefaultErrorHandler kafkaErrorHandler)
    {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, String>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(kafkaErrorHandler);
        return factory;
    }

    @Bean
    public NewTopic assetChangedTopic()
    {
        return TopicBuilder.name("forgeops.asset-changed.v1").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic maintenanceStartedTopic()
    {
        return TopicBuilder.name("forgeops.maintenance-work-order-started.v1").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic maintenanceCompletedTopic()
    {
        return TopicBuilder.name("forgeops.maintenance-work-order-completed.v1").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic maintenanceStartedDlt()
    {
        return TopicBuilder.name("forgeops.maintenance-work-order-started.v1.dlt").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic maintenanceCompletedDlt()
    {
        return TopicBuilder.name("forgeops.maintenance-work-order-completed.v1.dlt").partitions(3).replicas(1).build();
    }
}

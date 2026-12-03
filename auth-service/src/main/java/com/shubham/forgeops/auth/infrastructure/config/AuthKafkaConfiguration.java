package com.shubham.forgeops.auth.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;

@Configuration
@EnableScheduling
public class AuthKafkaConfiguration
{
    @Bean
    public NewTopic userChangedTopic()
    {
        return TopicBuilder.name("forgeops.user-changed.v1").partitions(3).replicas(1).build();
    }
}

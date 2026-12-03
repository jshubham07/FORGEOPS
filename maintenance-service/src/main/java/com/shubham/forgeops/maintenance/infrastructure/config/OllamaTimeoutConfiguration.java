package com.shubham.forgeops.maintenance.infrastructure.config;

import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class OllamaTimeoutConfiguration
{
    @Bean
    @ConditionalOnMissingBean(OllamaApi.class)
    public OllamaApi timedOllamaApi(RestClient.Builder restClientBuilder,
                                    ObjectProvider<WebClient.Builder> webClientBuilders,
                                    @Value("${spring.ai.ollama.base-url:http://localhost:11434}") String baseUrl,
                                    @Value("${forgeops.ai.connect-timeout:3s}") Duration connectTimeout,
                                    @Value("${forgeops.ai.read-timeout:90s}") Duration readTimeout)
    {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(connectTimeout).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(readTimeout);
        return OllamaApi.builder()
                .baseUrl(baseUrl)
                .restClientBuilder(restClientBuilder.requestFactory(requestFactory))
                .webClientBuilder(webClientBuilders.getIfAvailable())
                .build();
    }
}

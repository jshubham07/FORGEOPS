package com.shubham.forgeops.auth.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "forgeops.oauth2.google")
public record GoogleOAuthProperties(boolean enabled, String clientId, String clientSecret)
{

}

package com.shubham.forgeops.auth.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "forgeops.bootstrap.admin")
public record BootstrapAdminProperties(String email, String password, String displayName)
{

}

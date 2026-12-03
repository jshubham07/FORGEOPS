package com.shubham.forgeops.auth.infrastructure.config;

import com.shubham.forgeops.auth.application.port.in.BootstrapAdminUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "forgeops.bootstrap.admin", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(BootstrapAdminProperties.class)
public class BootstrapAdminRunner implements ApplicationRunner
{

    private static final Logger LOGGER = LoggerFactory.getLogger(BootstrapAdminRunner.class);

    private final BootstrapAdminProperties properties;
    private final BootstrapAdminUseCase bootstrapAdminUseCase;

    public BootstrapAdminRunner(
            BootstrapAdminProperties properties,
            BootstrapAdminUseCase bootstrapAdminUseCase
    )
    {
        this.properties = properties;
        this.bootstrapAdminUseCase = bootstrapAdminUseCase;
    }

    @Override
    public void run(ApplicationArguments args)
    {
        if (isBlank(properties.email()) || isBlank(properties.password()) || isBlank(properties.displayName()))
        {
            throw new IllegalStateException(
                    "Admin bootstrap is enabled but its email, password, and display name are not configured in application.yml."
            );
        }

        boolean created = bootstrapAdminUseCase.execute(
                properties.email(),
                properties.password(),
                properties.displayName()
        );
        if (created)
        {
            LOGGER.info("The configured Admin account was provisioned or synchronized.");
        }
        else
        {
            LOGGER.info("An Admin account already exists; bootstrap made no changes.");
        }
    }

    private boolean isBlank(String value)
    {
        return value == null || value.isBlank();
    }

}

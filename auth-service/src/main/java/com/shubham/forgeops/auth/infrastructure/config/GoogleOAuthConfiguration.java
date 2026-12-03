package com.shubham.forgeops.auth.infrastructure.config;

import com.shubham.forgeops.auth.infrastructure.security.GoogleOidcLoginSuccessHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import java.util.List;

@Configuration
@ConditionalOnProperty(prefix = "forgeops.oauth2.google", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(GoogleOAuthProperties.class)
public class GoogleOAuthConfiguration
{

    @Bean
    public ClientRegistrationRepository googleClientRegistrationRepository(GoogleOAuthProperties properties,
            @Value("${forgeops.ui.base-url:http://localhost:8080}") String uiBaseUrl)
    {
        if (properties.clientId() == null || properties.clientId().isBlank() ||
                properties.clientSecret() == null || properties.clientSecret().isBlank())
        {
            throw new IllegalStateException("Google OAuth is enabled but GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET are missing.");
        }

        ClientRegistration registration = ClientRegistration.withRegistrationId("google")
                .clientId(properties.clientId())
                .clientSecret(properties.clientSecret())
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri(uiBaseUrl.replaceAll("/+$", "") + "/login/oauth2/code/{registrationId}")
                .scope(List.of("openid", "profile", "email"))
                .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                .tokenUri("https://oauth2.googleapis.com/token")
                .userInfoUri("https://openidconnect.googleapis.com/v1/userinfo")
                .userNameAttributeName("sub")
                .clientName("Google")
                .build();
        return new InMemoryClientRegistrationRepository(registration);
    }

    @Bean
    @Order(1)
    public SecurityFilterChain googleOAuthFilterChain(
            HttpSecurity http,
            GoogleOidcLoginSuccessHandler successHandler,
            @org.springframework.beans.factory.annotation.Value("${forgeops.ui.base-url:http://localhost:8080}") String uiBaseUrl
    ) throws Exception
    {
        http
                .securityMatcher("/oauth2/**", "/login/oauth2/**")
                .csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .oauth2Login(oauth2 -> oauth2.successHandler(successHandler)
                        .failureHandler((request, response, exception) -> response.sendRedirect(uiBaseUrl.replaceAll("/$", "") + "/login?oauthError=google")));
        return http.build();
    }

}

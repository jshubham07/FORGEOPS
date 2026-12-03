package com.shubham.forgeops.asset.infrastructure.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.shubham.forgeops.asset.infrastructure.security.JwtCookieBearerTokenResolver;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Clock;
import java.util.Base64;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class AssetSecurityConfiguration
{
    @Bean
    public Clock systemClock()
    {
        return Clock.systemUTC();
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${forgeops.security.jwt.secret}") String secret)
    {
        return NimbusJwtDecoder.withSecretKey(hmacKey(secret))
                .macAlgorithm(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build();
    }

    @Bean
    public SecurityFilterChain assetSecurityFilterChain(HttpSecurity http, JwtCookieBearerTokenResolver resolver) throws Exception
    {
        http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize.requestMatchers(EndpointRequest.to("health")).permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(resource -> resource.bearerTokenResolver(resolver)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(authenticationConverter())));
        return http.build();
    }

    private JwtAuthenticationConverter authenticationConverter()
    {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter((Jwt jwt) -> {
            String role = jwt.getClaimAsString("role");
            return role == null || role.isBlank() ? List.of() : List.of(new SimpleGrantedAuthority("ROLE_" + role));
        });
        return converter;
    }

    private static SecretKey hmacKey(String encoded)
    {
        try
        {
            byte[] bytes = Base64.getDecoder().decode(encoded);
            if (bytes.length < 32) throw new IllegalStateException("JWT_SECRET must decode to at least 32 bytes.");
            return new SecretKeySpec(bytes, "HmacSHA256");
        }
        catch (IllegalArgumentException exception)
        {
            throw new IllegalStateException("JWT_SECRET must be Base64-encoded.", exception);
        }
    }
}

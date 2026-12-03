package com.shubham.forgeops.auth.infrastructure.security;

import com.shubham.forgeops.auth.application.port.out.TokenIssuerPort;
import com.shubham.forgeops.auth.domain.model.Account;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class JwtTokenIssuerAdapter implements TokenIssuerPort
{

    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final long accessTokenMinutes;

    public JwtTokenIssuerAdapter(
            JwtEncoder jwtEncoder,
            @Value("${forgeops.security.jwt.issuer:forgeops-auth}") String issuer,
            @Value("${forgeops.security.jwt.access-token-minutes:15}") long accessTokenMinutes
    )
    {
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.accessTokenMinutes = accessTokenMinutes;
    }

    @Override
    public IssuedToken issue(Account account)
    {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(accessTokenMinutes, ChronoUnit.MINUTES);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(account.id().toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("email", account.email())
                .claim("displayName", account.displayName())
                .claim("role", account.role().name())
                .build();
        String encoded = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        )).getTokenValue();
        return new IssuedToken(encoded, ChronoUnit.SECONDS.between(issuedAt, expiresAt));
    }

}

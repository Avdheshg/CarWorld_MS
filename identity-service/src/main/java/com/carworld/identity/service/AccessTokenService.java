package com.carworld.identity.service;

import com.carworld.identity.model.UserAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AccessTokenService {
    private final JwtEncoder encoder;
    private final String issuer;
    private final long lifetimeSeconds;

    public AccessTokenService(JwtEncoder encoder,
                              @Value("${identity.jwt.issuer}") String issuer,
                              @Value("${identity.jwt.lifetime-seconds}") long lifetimeSeconds) {
        this.encoder = encoder;
        this.issuer = issuer;
        this.lifetimeSeconds = lifetimeSeconds;
    }

    public Token issue(UserAccount user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(lifetimeSeconds))
                .subject(user.id().toString())
                .claim("email", user.email())
                .claim("name", user.name())
                .build();
        String value = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new Token(value, lifetimeSeconds);
    }

    public record Token(String value, long expiresIn) {}
}

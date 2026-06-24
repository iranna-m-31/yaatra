package com.yaatraa.config;

import com.yaatraa.security.Role;
import com.yaatraa.security.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  private final SecretKey key;
  private final long expirationSeconds;

  public JwtService(
      @Value("${yaatraa.jwt.secret:yaatraa-dev-secret-key-min-32-chars!!}") String secret,
      @Value("${yaatraa.jwt.expiration-seconds:86400}") long expirationSeconds) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.expirationSeconds = expirationSeconds;
  }

  public String generateToken(UserPrincipal principal) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(principal.getId())
        .claim("email", principal.getEmail())
        .claim("role", principal.getRole().name())
        .claim("displayName", principal.getDisplayName())
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(expirationSeconds)))
        .signWith(key)
        .compact();
  }

  public UserPrincipal parseToken(String token) {
    Claims claims =
        Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    return new UserPrincipal(
        claims.getSubject(),
        claims.get("email", String.class),
        "",
        Role.fromString(claims.get("role", String.class)),
        claims.get("displayName", String.class));
  }
}

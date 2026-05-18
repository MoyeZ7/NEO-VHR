package com.neovhr.security;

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
  private final String issuer;
  private final long expireMinutes;
  private final SecretKey secretKey;

  public JwtService(@Value("${jwt.issuer}") String issuer,
      @Value("${jwt.expire-minutes}") long expireMinutes,
      @Value("${jwt.secret}") String secret) {
    this.issuer = issuer;
    this.expireMinutes = expireMinutes;
    this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  public String createToken(LoginUserDetails user) {
    Instant now = Instant.now();
    return Jwts.builder()
        .issuer(issuer)
        .subject(user.getUsername())
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(expireMinutes * 60)))
        .claim("userId", user.getUserId())
        .claim("deptId", user.getDeptId())
        .claim("dataScope", user.getDataScope())
        .claim("roles", user.getRoles())
        .claim("permissions", user.getPermissions())
        .signWith(secretKey)
        .compact();
  }

  public Claims parse(String token) {
    return Jwts.parser()
        .verifyWith(secretKey)
        .requireIssuer(issuer)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }
}

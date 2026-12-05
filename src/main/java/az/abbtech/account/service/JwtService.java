package az.abbtech.account.service;

import az.abbtech.account.config.AccountPrincipal;
import az.abbtech.account.entity.Role;
import az.abbtech.account.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {
    public static final long EXPIRES_IN_SECONDS = 3600;
    private static final String ISSUER = "account-ms";

    private final SecretKey key;
    private final JwtParser parser;

    public JwtService(@Value("${app.jwt.secret}") String secret) {
        byte[] decoded = Base64.getDecoder().decode(secret);
        if (decoded.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET must contain at least 32 Base64-encoded bytes");
        }

        key = new SecretKeySpec(decoded, "HmacSHA256");
        parser = Jwts.parser().verifyWith(key).requireIssuer(ISSUER)
                .sig().clear().add(Jwts.SIG.HS256).and()
                .build();
    }

    public String issue(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(EXPIRES_IN_SECONDS)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public AccountPrincipal verify(String token) {
        Claims claims = parser.parseSignedClaims(token).getPayload();
        String email = claims.getSubject();
        Long userId = claims.get("userId", Long.class);
        String role = claims.get("role", String.class);
        if (email == null || email.isBlank() || userId == null || userId <= 0
                || role == null || claims.getExpiration() == null) {
            throw new MalformedJwtException("Required account claims are missing");
        }

        return new AccountPrincipal(userId, email, Role.valueOf(role));
    }
}

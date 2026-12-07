package az.abbtech.account.service;

import az.abbtech.account.config.AccountPrincipal;
import az.abbtech.account.entity.Role;
import az.abbtech.account.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtServiceTest {
    private static final byte[] KEY = new byte[32];
    private final JwtService tokens = new JwtService(Base64.getEncoder().encodeToString(KEY));

    @Test
    void issuesAnHourLongTokenWithTheUserIdentityAndRole() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(42L);
        when(user.getEmail()).thenReturn("ana@example.test");
        when(user.getRole()).thenReturn(Role.USER);

        String token = tokens.issue(user);

        assertThat(tokens.verify(token)).isEqualTo(new AccountPrincipal(42L, "ana@example.test", Role.USER));
        var claims = Jwts.parser().verifyWith(new SecretKeySpec(KEY, "HmacSHA256"))
                .build().parseSignedClaims(token).getPayload();
        assertThat(claims.getExpiration().toInstant())
                .isEqualTo(claims.getIssuedAt().toInstant().plusSeconds(3600));
    }

    @Test
    void rejectsAnExpiredToken() {
        String token = Jwts.builder()
                .issuer("account-ms")
                .subject("ana@example.test")
                .claim("userId", 42)
                .claim("role", "USER")
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(new SecretKeySpec(KEY, "HmacSHA256"), Jwts.SIG.HS256)
                .compact();

        assertThatThrownBy(() -> tokens.verify(token)).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void rejectsATokenSignedWithAnotherKey() {
        byte[] other = new byte[32];
        other[0] = 1;
        String token = Jwts.builder()
                .issuer("account-ms")
                .subject("ana@example.test")
                .claim("userId", 42)
                .claim("role", "USER")
                .expiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(new SecretKeySpec(other, "HmacSHA256"), Jwts.SIG.HS256)
                .compact();

        assertThatThrownBy(() -> tokens.verify(token)).isInstanceOf(JwtException.class);
    }
}

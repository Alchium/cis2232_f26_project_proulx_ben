package ca.hccis.fortnite.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SecurityHelperTest {

    private final SecurityHelper helper = new SecurityHelper();

    private Jwt jwtWithEmail(String email) {
        Jwt.Builder builder = Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .claim("sub", "12345");
        if (email != null) {
            builder.claim("email", email);
        }
        return builder.build();
    }

    @Test
    void hasAllowedEmail_trueForGmailAddress() {
        assertTrue(helper.hasAllowedEmail(jwtWithEmail("someone@gmail.com")));
    }

    @Test
    void hasAllowedEmail_falseForNonGmailAddress() {
        assertFalse(helper.hasAllowedEmail(jwtWithEmail("someone@yahoo.com")));
    }

    @Test
    void hasAllowedEmail_falseWhenEmailClaimMissing() {
        assertFalse(helper.hasAllowedEmail(jwtWithEmail(null)));
    }
}
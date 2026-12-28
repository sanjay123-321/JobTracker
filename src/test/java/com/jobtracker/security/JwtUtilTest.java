package com.jobtracker.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private static final String SECRET = "test-secret-that-is-at-least-32-characters";
    private final JwtUtil jwt = new JwtUtil(SECRET, 60_000);

    @Test
    void validTokenGivesBackTheEmail() {
        String token = jwt.generateToken("sanjay@example.com");
        assertTrue(jwt.isTokenValid(token));
        assertEquals("sanjay@example.com", jwt.extractEmail(token));
    }

    @Test
    void expiredTokenIsRejected() {
        assertFalse(jwt.isTokenValid(new JwtUtil(SECRET, -1000).generateToken("sanjay@example.com")));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        JwtUtil other = new JwtUtil("another-secret-that-is-32-characters-long", 60_000);
        assertFalse(jwt.isTokenValid(other.generateToken("sanjay@example.com")));
    }
}

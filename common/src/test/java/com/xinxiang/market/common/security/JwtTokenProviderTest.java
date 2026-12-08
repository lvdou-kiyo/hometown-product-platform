package com.xinxiang.market.common.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {
    private static final String SECRET = "unit-test-secret-with-at-least-32-characters";

    @Test
    void createsAndParsesToken() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);
        LoginUser source = new LoginUser(12L, "student01", "STUDENT", "王同学");

        String token = provider.createToken(source);
        LoginUser parsed = provider.parseToken(token);

        assertTrue(provider.isValid(token));
        assertEquals(source.getId(), parsed.getId());
        assertEquals(source.getUsername(), parsed.getUsername());
        assertEquals(source.getRole(), parsed.getRole());
        assertEquals(source.getRealName(), parsed.getRealName());
    }

    @Test
    void rejectsTamperedToken() {
        JwtTokenProvider provider = new JwtTokenProvider(SECRET, 60);
        String token = provider.createToken(new LoginUser(1L, "admin01", "ADMIN", "管理员"));

        assertFalse(provider.isValid(token + "tampered"));
    }

    @Test
    void rejectsShortSecret() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtTokenProvider("too-short", 60));
    }
}

package com.eventmanager.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashAndVerifyValidPassword() {
        String hash = PasswordUtil.hash("SecurePass@2026");
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$"));
        assertTrue(PasswordUtil.verify("SecurePass@2026", hash));
        assertFalse(PasswordUtil.verify("WrongPassword", hash));
    }

    @Test
    void verifyRejectsNullOrMalformedHash() {
        assertFalse(PasswordUtil.verify("abc", null));
        assertFalse(PasswordUtil.verify("abc", "not-a-bcrypt-hash"));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hash("   "));
    }
}

package com.eventmanager.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CsrfTokenUtilTest {

    @Test
    void generatesDistinctCryptographicHexTokens() {
        String first = CsrfTokenUtil.generateToken();
        String second = CsrfTokenUtil.generateToken();
        assertEquals(64, first.length());
        assertEquals(64, second.length());
        assertNotEquals(first, second);
    }
}

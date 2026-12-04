package com.eventmanager.util;

import com.eventmanager.exception.ValidationException;
import com.eventmanager.model.Role;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void requireEmailNormalizesAndValidates() {
        assertEquals("user@example.com", ValidationUtil.requireEmail("  User@Example.com "));
        assertThrows(ValidationException.class, () -> ValidationUtil.requireEmail("invalid-email"));
    }

    @Test
    void requireIntInRangeEnforcesBounds() {
        assertEquals(3, ValidationUtil.requireIntInRange("3", "Quantity", 1, 5));
        assertThrows(ValidationException.class, () -> ValidationUtil.requireIntInRange("0", "Quantity", 1, 5));
        assertThrows(ValidationException.class, () -> ValidationUtil.requireIntInRange("abc", "Quantity", 1, 5));
    }

    @Test
    void requireNonNegativeMoneyAndDateWork() {
        assertEquals(new BigDecimal("499.50"), ValidationUtil.requireNonNegativeMoney("499.50", "Price"));
        assertThrows(ValidationException.class, () -> ValidationUtil.requireNonNegativeMoney("-1.00", "Price"));
        assertEquals(LocalDate.of(2027, 1, 15), ValidationUtil.requireDate("2027-01-15", "Event Date"));
    }

    @Test
    void parseEnumValidatesCaseInsensitively() {
        assertEquals(Role.ORGANIZER, ValidationUtil.parseEnum(Role.class, "organizer", "Role"));
        assertThrows(ValidationException.class, () -> ValidationUtil.parseEnum(Role.class, "SUPERUSER", "Role"));
    }
}

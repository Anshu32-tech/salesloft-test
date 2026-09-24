package com.vis.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards the boxed-type comparison that previously made every publish and every re-save of
 * an existing draft fail with "Version mismatch: expected 0, got 0".
 */
class RosterServiceVersionTest {

    private boolean versionMatches(Long current, Integer expected) {
        return (boolean) ReflectionTestUtils.invokeMethod(
                RosterService.class, "versionMatches", current, expected);
    }

    @Test
    void versionMatches_sameNumberAcrossLongAndInteger_matches() {
        assertTrue(versionMatches(0L, 0), "Long 0 and Integer 0 refer to the same version");
        assertTrue(versionMatches(1L, 1));
        assertTrue(versionMatches(42L, 42));
    }

    @Test
    void versionMatches_differentNumbers_doNotMatch() {
        assertFalse(versionMatches(2L, 0));
        assertFalse(versionMatches(0L, 1));
    }

    @Test
    void versionMatches_nullOnEitherSide_doesNotMatch() {
        assertFalse(versionMatches(null, 0));
        assertFalse(versionMatches(0L, null));
        assertFalse(versionMatches(null, null));
    }

    @Test
    void boxedEqualsWouldHaveFailed_documentingTheOriginalDefect() {
        Long current = 0L;
        Integer expected = 0;

        // Long.equals(Integer) is false whatever the numbers are - the original bug.
        assertNotEquals(current, (Object) expected);
        // The replacement compares numeric values instead.
        assertTrue(versionMatches(current, expected));
    }
}

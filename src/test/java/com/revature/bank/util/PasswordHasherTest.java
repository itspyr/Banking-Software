package com.revature.bank.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void hashIsNotThePlainPassword() {
        String hash = PasswordHasher.hash("secret123");
        assertNotEquals("secret123", hash);
        assertTrue(hash.startsWith("$2a$"));
    }

    @Test
    void correctPasswordMatches() {
        String hash = PasswordHasher.hash("secret123");
        assertTrue(PasswordHasher.matches("secret123", hash));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        String hash = PasswordHasher.hash("secret123");
        assertFalse(PasswordHasher.matches("Secret123", hash));
    }

    @Test
    void samePasswordGivesDifferentHashes() {
        assertNotEquals(PasswordHasher.hash("secret123"), PasswordHasher.hash("secret123"));
    }

    @Test
    void garbageStoredHashReturnsFalse() {
        assertFalse(PasswordHasher.matches("secret123", "not-a-hash"));
        assertFalse(PasswordHasher.matches(null, "not-a-hash"));
    }

    @Test
    void emptyPasswordIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
    }
}
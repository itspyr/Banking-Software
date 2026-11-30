package com.revature.bank.service;

import com.revature.bank.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TagNormalizerTest {

    @Test
    void trimsLowercasesAndHyphenates() {
        assertEquals("customer-request", TagNormalizer.normalizeTag("  Customer Request "));
    }

    @Test
    void stripsJunkAndExtraHyphens() {
        assertEquals("fraud-review", TagNormalizer.normalizeTag("--Fraud!!  Review--"));
    }

    @Test
    void removesDuplicatesAndBlanks() {
        assertEquals(List.of("wire-transfer", "customer-request"),
                TagNormalizer.normalize(List.of("Wire Transfer", "WIRE_TRANSFER", " ", "customer request")));
    }

    @Test
    void rejectsAllBlankTags() {
        assertThrows(ValidationException.class, () -> TagNormalizer.normalize(List.of(" ", "")));
    }

    @Test
    void parsesCommaSeparatedInput() {
        assertEquals(List.of("wire-transfer", "customer-request", "identity-verified"),
                TagNormalizer.parse("Wire Transfer, customer request,,identity-verified, wire transfer"));
    }
    @Test
    void rejectsTagThatDoesNotStartWithLetter() {
        assertThrows(ValidationException.class, () -> TagNormalizer.parse("0"));
        assertThrows(ValidationException.class, () -> TagNormalizer.parse("general, 123"));
    }
}
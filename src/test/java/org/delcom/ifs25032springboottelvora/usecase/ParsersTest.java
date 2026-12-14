package org.delcom.ifs25032springboottelvora.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class ParsersTest {
    @Test
    void number() throws Exception {
        assertEquals(12, Parsers.number("  12 ", "X"));
        assertThrows(ValidationException.class, () -> Parsers.number(null, "X"));
        assertThrows(ValidationException.class, () -> Parsers.number("  ", "X"));
        assertThrows(ValidationException.class, () -> Parsers.number("abc", "X"));
    }

    @Test
    void nonNegativeAndPositive() throws Exception {
        assertEquals(0, Parsers.nonNegative("0", "X"));
        assertThrows(ValidationException.class, () -> Parsers.nonNegative("-1", "X"));
        assertEquals(5, Parsers.positive("5", "X"));
        assertThrows(ValidationException.class, () -> Parsers.positive("0", "X"));
    }
}

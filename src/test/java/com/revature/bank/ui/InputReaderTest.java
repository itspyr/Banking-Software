package com.revature.bank.ui;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InputReaderTest {

    private InputReader reader(String typed) {
        return new InputReader(new Scanner(typed));
    }

    @Test
    void readIntSkipsBadInputUntilValid() {
        assertEquals(3, reader("abc\n7\n3\n").readInt("> ", 1, 3));
    }

    @Test
    void readMoneyRejectsNegativeAndTooManyDecimals() {
        assertEquals(new BigDecimal("1250.50"),
                reader("-5\n5.123\n$1,250.50\n").readMoney("> "));
    }

    @Test
    void readYesNoAcceptsYesAfterJunk() {
        assertTrue(reader("maybe\nYES\n").readYesNo("> "));
    }

    @Test
    void optionalTextReturnsNullWhenBlank() {
        assertNull(reader("\n").readOptionalText("> "));
    }

    @Test
    void optionalPositiveIntRePromptsThenAcceptsBlankOrNumber() {
        assertEquals(7, reader("abc\n-2\n7\n").readOptionalPositiveInt("> "));
        assertNull(reader("\n").readOptionalPositiveInt("> "));
    }
}

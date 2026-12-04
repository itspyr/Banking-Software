package com.revature.bank.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputReader {

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    // blank = null; otherwise must be YYYY-MM-DD
    public LocalDate readOptionalDate(String prompt) {
        while (true) {
            String text = readOptionalText(prompt);
            if (text == null) {
                return null;
            }
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                System.out.println("Use the format YYYY-MM-DD, like 2026-12-01.");
            }
        }
    }

    // keeps asking until something non-blank is typed
    public String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This can't be empty. Try again.");
        }
    }
    public int readPositiveInt(String prompt) {
        while (true) {
            String line = readText(prompt);
            try {
                int value = Integer.parseInt(line);
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a whole number greater than 0.");
        }
    }

    // blank = null; otherwise a whole number greater than 0 (for optional IDs)
    public Integer readOptionalPositiveInt(String prompt) {
        while (true) {
            String line = readOptionalText(prompt);
            if (line == null) {
                return null;
            }
            try {
                int value = Integer.parseInt(line);
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a whole number greater than 0, or leave it blank.");
        }
    }

    // blank is allowed, returns null (for "skip this filter")
    public String readOptionalText(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        return line.isEmpty() ? null : line;
    }

    // whole number between min and max, e.g. menu choices
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readText(prompt);
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // falls through to the message below
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    // positive dollar amount, max 2 decimal places
    public BigDecimal readMoney(String prompt) {
        while (true) {
            String line = readText(prompt).replace("$", "").replace(",", "");
            try {
                BigDecimal amount = new BigDecimal(line);
                if (amount.signum() > 0 && amount.scale() <= 2) {
                    return amount;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a positive amount like 25 or 25.50.");
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String line = readText(prompt + " (y/n): ").toLowerCase();
            if (line.equals("y") || line.equals("yes")) return true;
            if (line.equals("n") || line.equals("no")) return false;
            System.out.println("Please type y or n.");
        }
    }
}
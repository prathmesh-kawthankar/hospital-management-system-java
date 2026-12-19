package com.hospital.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class InputValidator {

    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    public int readOptionalInt(String prompt, int currentValue) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Enter a valid integer or press Enter to keep " + currentValue + ".");
            }
        }
    }

    public int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a positive number (greater than 0).");
        }
    }

    public BigDecimal readBigDecimal(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a valid decimal number (e.g., 500.00).");
            }
        }
    }

    public BigDecimal readOptionalBigDecimal(String prompt, BigDecimal defaultValue) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return defaultValue;
            }
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Enter a valid number or press Enter for " + defaultValue + ".");
            }
        }
    }

    public String readRequiredString(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field is required. Please enter a value.");
        }
    }

    public String readOptionalString(String prompt) {
        String line = readLine(prompt);
        return line.isEmpty() ? null : line;
    }

    public String readStringKeepCurrent(String prompt, String currentValue) {
        String line = readLine(prompt);
        return line.isEmpty() ? currentValue : line;
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Please use YYYY-MM-DD format (e.g., 2026-12-25).");
            }
        }
    }

    public LocalDate readOptionalDate(String prompt, LocalDate currentValue) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return currentValue;
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD or press Enter to keep " + currentValue + ".");
            }
        }
    }

    public LocalTime readTime(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return LocalTime.parse(line).withNano(0);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid time. Please use HH:MM or HH:MM:SS format (e.g., 10:30).");
            }
        }
    }

    public LocalTime readOptionalTime(String prompt, LocalTime currentValue) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return currentValue;
            }
            try {
                return LocalTime.parse(line).withNano(0);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid time. Use HH:MM or press Enter to keep " + currentValue + ".");
            }
        }
    }

    public boolean readConfirm(String prompt) {
        while (true) {
            String line = readLine(prompt + " (y/n): ").toLowerCase();
            if ("y".equals(line) || "yes".equals(line)) {
                return true;
            }
            if ("n".equals(line) || "no".equals(line)) {
                return false;
            }
            System.out.println("Please enter 'y' for yes or 'n' for no.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Input stream closed.");
        }
        return scanner.nextLine().trim();
    }
}

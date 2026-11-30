package com.revature.bank.ui;

import com.revature.bank.model.ActivityLog;
import com.revature.bank.model.Employee;
import com.revature.bank.service.ActivityLogService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ActivityLogMenu {

    private final ActivityLogService logService;
    private final InputReader in;

    public ActivityLogMenu(ActivityLogService logService, InputReader in) {
        this.logService = logService;
        this.in = in;
    }

    public void show(Employee employee) {
        while (true) {
            System.out.println();
            System.out.println("=== Activity Logs ===");
            System.out.println("1. View log for an account");
            System.out.println("2. Filter logs (employee, action, dates)");
            System.out.println("0. Back");
            int choice = in.readInt("Choose: ", 0, 2);
            if (choice == 0) {
                return;
            }
            try {
                if (choice == 1) {
                    int accountId = in.readPositiveInt("Account number: ");
                    print(logService.getAccountLog(employee, accountId));
                } else {
                    filter(employee);
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void filter(Employee employee) {
        System.out.println("Leave any field blank to skip it.");
        String emp = in.readOptionalText("Employee ID: ");
        String action = in.readOptionalText("Action (e.g. CREATE_NOTE, WIRE_TRANSFER): ");
        LocalDateTime from = readDate("From date (YYYY-MM-DD): ", false);
        LocalDateTime to = readDate("To date (YYYY-MM-DD): ", true);

        Integer employeeId = emp == null ? null : Integer.valueOf(emp);
        print(logService.filterLogs(employee, employeeId, action, from, to));
    }

    // blank = no date; endOfDay = include the whole "to" day
    private LocalDateTime readDate(String prompt, boolean endOfDay) {
        while (true) {
            String text = in.readOptionalText(prompt);
            if (text == null) {
                return null;
            }
            try {
                LocalDate d = LocalDate.parse(text);
                return endOfDay ? d.atTime(23, 59, 59) : d.atStartOfDay();
            } catch (DateTimeParseException e) {
                System.out.println("Use the format YYYY-MM-DD, like 2026-11-30.");
            }
        }
    }

    private void print(List<ActivityLog> logs) {
        if (logs.isEmpty()) {
            System.out.println("No log entries found.");
            return;
        }
        for (ActivityLog log : logs) {
            System.out.println("- " + log);
        }
    }
}
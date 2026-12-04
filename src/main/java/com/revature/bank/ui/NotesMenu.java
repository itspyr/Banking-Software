package com.revature.bank.ui;

import com.revature.bank.model.AccountNote;
import com.revature.bank.model.Employee;
import com.revature.bank.service.NoteService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class NotesMenu {

    private final NoteService noteService;
    private final InputReader in;

    public NotesMenu(NoteService noteService, InputReader in) {
        this.noteService = noteService;
        this.in = in;
    }

    public void show(Employee employee) {
        while (true) {
            System.out.println();
            System.out.println("=== Account Notes ===");
            System.out.println("1. Add a note");
            System.out.println("2. View notes on an account");
            System.out.println("3. Search notes by tag");
            System.out.println("4. Filter notes by author or date");
            System.out.println("5. Accounts with open suspicious-activity flags");
            System.out.println("0. Back");
            int choice = in.readInt("Choose: ", 0, 5);
            if (choice == 0) {
                return;
            }
            try {
                switch (choice) {
                    case 1 -> addNote(employee);
                    case 2 -> viewNotes(employee);
                    case 3 -> searchByTag(employee);
                    case 4 -> filterNotes(employee);
                    case 5 -> showOpenFlags(employee);
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addNote(Employee employee) {
        int accountId = in.readPositiveInt("Account number: ");
        String text = in.readText("Note: ");
        System.out.println("Tags in use: " + String.join(", ", noteService.getTagSuggestions(employee)));
        String tags = in.readText("Tags (comma-separated): ");

        AccountNote note = noteService.addNote(employee, accountId, text, tags, null);
        System.out.println("Saved with tags " + note.getTags());
    }

    private void viewNotes(Employee employee) {
        int accountId = in.readPositiveInt("Account number: ");
        printNotes(noteService.getNotes(employee, accountId));
    }

    private void searchByTag(Employee employee) {
        String tags = in.readText("Tags to search (comma-separated): ");
        boolean matchAll = in.readYesNo("Notes must have ALL these tags?");
        Integer accountId = in.readOptionalPositiveInt("Account number (blank = all accounts): ");
        printNotes(noteService.searchByTags(employee, accountId, tags, matchAll));
    }

    // US-31
    private void filterNotes(Employee employee) {
        System.out.println("Leave any field blank to skip it.");
        Integer accountId = in.readOptionalPositiveInt("Account number: ");
        Integer authorId = in.readOptionalPositiveInt("Author (employee ID): ");
        LocalDate fromDay = in.readOptionalDate("From date (YYYY-MM-DD): ");
        LocalDate toDay = in.readOptionalDate("To date (YYYY-MM-DD): ");

        LocalDateTime from = fromDay == null ? null : fromDay.atStartOfDay();
        LocalDateTime to = toDay == null ? null : toDay.atTime(23, 59, 59);   // include the whole day
        printNotes(noteService.filterNotes(employee, accountId, authorId, from, to));
    }

    private void showOpenFlags(Employee employee) {
        List<Integer> accounts = noteService.getOpenSuspiciousAccounts(employee);
        System.out.println(accounts.isEmpty()
                ? "No open suspicious-activity flags."
                : "Accounts needing review: " + accounts);
    }

    private void printNotes(List<AccountNote> notes) {
        if (notes.isEmpty()) {
            System.out.println("No notes found.");
            return;
        }
        for (AccountNote n : notes) {
            System.out.println("- " + n);
        }
    }
}

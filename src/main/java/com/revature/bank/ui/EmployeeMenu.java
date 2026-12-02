package com.revature.bank.ui;

import com.revature.bank.model.Account;
import com.revature.bank.model.Customer;
import com.revature.bank.model.Employee;
import com.revature.bank.model.Transaction;
import com.revature.bank.service.ActionResult;
import com.revature.bank.service.EmployeeService;
import com.revature.bank.service.NoteService;

import java.math.BigDecimal;
import java.util.List;

public class EmployeeMenu {

    private final EmployeeService employeeService;
    private final NoteService noteService;
    private final NotesMenu notesMenu;
    private final ActivityLogMenu logMenu;
    private final InputReader in;

    public EmployeeMenu(EmployeeService employeeService, NoteService noteService,
                        NotesMenu notesMenu, ActivityLogMenu logMenu, InputReader in) {
        this.employeeService = employeeService;
        this.noteService = noteService;
        this.notesMenu = notesMenu;
        this.logMenu = logMenu;
        this.in = in;
    }

    public void show(Employee e) {
        while (true) {
            System.out.println();
            System.out.println("=== Employee Menu (" + e.getFirstName() + " " + e.getLastName() + ") ===");
            System.out.println("1. Look up a customer");
            System.out.println("2. View account history");
            System.out.println("3. Wire transfer");
            System.out.println("4. Freeze an account");
            System.out.println("5. Unfreeze an account");
            System.out.println("6. Account notes");
            System.out.println("7. Activity logs");
            System.out.println("0. Log out");
            int choice = in.readInt("Choose: ", 0, 7);
            if (choice == 0) {
                System.out.println("Logged out.");
                return;
            }
            try {
                switch (choice) {
                    case 1 -> lookup(e);
                    case 2 -> history(e);
                    case 3 -> wire(e);
                    case 4 -> changeStatus(e, true);
                    case 5 -> changeStatus(e, false);
                    case 6 -> notesMenu.show(e);
                    case 7 -> logMenu.show(e);
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void lookup(Employee e) {
        Customer c = employeeService.findCustomer(e, in.readText("Customer email: "));
        System.out.println(c);
        List<Account> accounts = employeeService.getCustomerAccounts(e, c.getCustomerId());
        if (accounts.isEmpty()) System.out.println("No accounts.");
        accounts.forEach(a -> System.out.println("  " + a));
    }

    private void history(Employee e) {
        int num = in.readPositiveInt("Account number: ");
        List<Transaction> list = employeeService.getAccountHistory(e, num);
        if (list.isEmpty()) System.out.println("No transactions.");
        list.forEach(t -> System.out.println("  " + t));
    }

    private void wire(Employee e) {
        int from = in.readPositiveInt("From account: ");
        int to = in.readPositiveInt("To account: ");
        BigDecimal amt = in.readMoney("Amount: $");
        String note = in.readText("Reason / note (required): ");
        String tags = in.readText("Tags (wire-transfer is added for you): ");
        report(e, from, employeeService.wireTransfer(e, from, to, amt, note, tags), tags);
    }

    private void changeStatus(Employee e, boolean freeze) {
        int num = in.readPositiveInt("Account number: ");
        String note = in.readText("Reason / note (required): ");
        String tags = in.readText("Tags: ");
        ActionResult r = freeze
                ? employeeService.freeze(e, num, note, tags)
                : employeeService.unfreeze(e, num, note, tags);
        report(e, num, r, tags);
    }

    // US-46: the Postgres change stands; if the note didn't save, warn and let them retry
    private void report(Employee e, int accountNumber, ActionResult r, String tags) {
        System.out.println("Done: " + r.summary());
        if (!r.logSaved()) {
            System.out.println("WARNING: the activity log entry could not be saved.");
        }
        while (!r.noteSaved()) {
            System.out.println("WARNING: the action went through, but the note could not be saved.");
            if (!in.readYesNo("Re-enter the note now?")) {
                System.out.println("No note saved. Please add one later from Account notes.");
                return;
            }
            try {
                noteService.addNote(e, accountNumber, in.readText("Note: "), tags, null);
                System.out.println("Note saved.");
                return;
            } catch (RuntimeException ex) {
                System.out.println("Still failing: " + ex.getMessage());
            }
        }
    }
}
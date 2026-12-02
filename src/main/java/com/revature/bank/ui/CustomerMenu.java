package com.revature.bank.ui;

import com.revature.bank.model.Account;
import com.revature.bank.model.Customer;
import com.revature.bank.model.Transaction;
import com.revature.bank.service.AccountService;
import com.revature.bank.service.AuthService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CustomerMenu {
    private final AccountService accountService;
    private final AuthService authService;
    private final InputReader in;

    public CustomerMenu(AccountService accountService, AuthService authService, InputReader in) {
        this.accountService = accountService;
        this.authService = authService;
        this.in = in;
    }

    public void show(Customer customer) {
        int id = customer.getCustomerId();
        while (true) {
            System.out.println();
            System.out.println("=== My Banking (" + customer.getFirstName() + ") ===");
            System.out.println("1. View my profile");
            System.out.println("2. View my accounts");
            System.out.println("3. Open an account");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. Transaction history");
            System.out.println("7. Close an account");
            System.out.println("8. Transfer");
            System.out.println("9. Update my profile");
            System.out.println("0. Log out");
            int choice = in.readInt("Choose: ", 0, 9);
            if (choice == 0) {
                System.out.println("Logged out.");
                return;
            }
            try {
                switch (choice) {
                    case 1 -> System.out.println(customer);
                    case 2 -> {
                        List<Account> accounts = accountService.getMyAccounts(id);
                        if (accounts.isEmpty()) System.out.println("You have no accounts yet.");
                        accounts.forEach(System.out::println);
                    }
                    case 3 -> {
                        int t = in.readInt("1. Checking  2. Savings: ", 1, 2);
                        Account a = accountService.openAccount(id, t == 1 ? "CHECKING" : "SAVINGS");
                        System.out.println("Opened: " + a);
                    }
                    case 4 -> {
                        int num = in.readPositiveInt("Account number: ");
                        BigDecimal amt = in.readMoney("Amount: $");
                        Account a = accountService.deposit(id, num, amt);
                        System.out.println("Deposited $" + amt + ". New balance: $" + a.getAccountBalance());
                    }
                    case 5 -> {
                        int num = in.readPositiveInt("Account number: ");
                        BigDecimal amt = in.readMoney("Amount: $");
                        Account a = accountService.withdraw(id, num, amt);
                        System.out.println("Withdrew $" + amt + ". New balance: $" + a.getAccountBalance());
                    }
                    case 6 -> {
                        int num = in.readPositiveInt("Account number: ");
                        System.out.println("Filters (leave blank to skip):");
                        String type = in.readOptionalText("Type (DEPOSIT, WITHDRAWAL, TRANSFER): ");
                        LocalDate from = in.readOptionalDate("From (YYYY-MM-DD): ");
                        LocalDate to = in.readOptionalDate("To (YYYY-MM-DD): ");
                        List<Transaction> list = accountService.getHistory(id, num, type, from, to);
                        if (list.isEmpty()) System.out.println("No matching transactions.");
                        list.forEach(System.out::println);
                    }
                    case 7 -> {
                        int num = in.readPositiveInt("Account number: ");
                        if (in.readYesNo("Close account " + num + "?")) {
                            accountService.closeAccount(id, num);
                            System.out.println("Account closed.");
                        }
                    }
                    case 8 -> {
                        int from = in.readPositiveInt("From account: ");
                        int to = in.readPositiveInt("To account: ");
                        BigDecimal amt = in.readMoney("Amount: $");
                        Account a = accountService.transfer(id, from, to, amt);
                        System.out.println("Transferred $" + amt + ". New balance: $" + a.getAccountBalance());
                    }
                    case 9 -> {
                        System.out.println("Leave blank to keep the current value.");
                        authService.updateProfile(customer,
                                in.readOptionalText("First name (" + customer.getFirstName() + "): "),
                                in.readOptionalText("Last name (" + customer.getLastName() + "): "),
                                in.readOptionalText("Email (" + customer.getEmail() + "): "),
                                in.readOptionalText("Phone (" + customer.getPhone() + "): "));
                        System.out.println("Profile updated: " + customer);
                    }
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
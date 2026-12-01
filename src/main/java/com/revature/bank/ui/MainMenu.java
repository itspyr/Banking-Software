package com.revature.bank.ui;

import com.revature.bank.model.Customer;
import com.revature.bank.model.Employee;
import com.revature.bank.service.AuthService;

public class MainMenu {

    private final AuthService auth;
    private final CustomerMenu customerMenu;
    private final EmployeeMenu employeeMenu;
    private final InputReader in;

    public MainMenu(AuthService auth, CustomerMenu customerMenu,
                    EmployeeMenu employeeMenu, InputReader in) {
        this.auth = auth;
        this.customerMenu = customerMenu;
        this.employeeMenu = employeeMenu;
        this.in = in;
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("=== Welcome to the Bank ===");
            System.out.println("1. Customer login");
            System.out.println("2. Register");
            System.out.println("3. Employee login");
            System.out.println("0. Exit");
            int choice = in.readInt("Choose: ", 0, 3);
            if (choice == 0) {
                System.out.println("Goodbye.");
                return;
            }
            try {
                switch (choice) {
                    case 1 -> customerLogin();
                    case 2 -> register();
                    case 3 -> employeeLogin();
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void customerLogin() {
        String email = in.readText("Email: ");
        String password = in.readText("Password: ");
        Customer c = auth.loginCustomer(email, password);
        System.out.println("Welcome, " + c.getFirstName() + ".");
        customerMenu.show(c);
    }

    private void register() {
        String first = in.readText("First name: ");
        String last = in.readText("Last name: ");
        String email = in.readText("Email: ");
        String password = in.readText("Password (8+ characters): ");
        String phone = in.readOptionalText("Phone (optional): ");
        Customer c = auth.register(first, last, email, password, phone);
        System.out.println("Registered! You can now log in as " + c.getEmail() + ".");
    }

    private void employeeLogin() {
        String email = in.readText("Email: ");
        String password = in.readText("Password: ");
        Employee e = auth.loginEmployee(email, password);
        System.out.println("Welcome, " + e.getFirstName() + ".");
        employeeMenu.show(e);
    }
}
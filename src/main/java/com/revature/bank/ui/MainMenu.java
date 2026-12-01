package com.revature.bank.ui;

import com.revature.bank.model.Employee;
import com.revature.bank.service.AuthService;

public class MainMenu {

    private final AuthService auth;
    private final EmployeeMenu employeeMenu;
    private final InputReader in;

    public MainMenu(AuthService auth, EmployeeMenu employeeMenu, InputReader in) {
        this.auth = auth;
        this.employeeMenu = employeeMenu;
        this.in = in;
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("=== Welcome to the Bank ===");
            System.out.println("1. Employee login");
            System.out.println("0. Exit");
            int choice = in.readInt("Choose: ", 0, 1);
            if (choice == 0) {
                System.out.println("Goodbye.");
                return;
            }
            employeeLogin();
        }
    }

    private void employeeLogin() {
        String email = in.readText("Email: ");
        String password = in.readText("Password: ");
        try {
            Employee e = auth.loginEmployee(email, password);
            System.out.println("Welcome, " + e.getFirstName() + ".");
            employeeMenu.show(e);
        } catch (RuntimeException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}
package com.revature.bank.ui;

import com.revature.bank.model.Customer;

public class CustomerMenu {

    private final InputReader in;

    public CustomerMenu(InputReader in) {
        this.in = in;
    }

    public void show(Customer customer) {
        while (true) {
            System.out.println();
            System.out.println("=== My Banking (" + customer.getFirstName() + ") ===");
            System.out.println("1. View my profile");
            System.out.println("0. Log out");
            int choice = in.readInt("Choose: ", 0, 1);
            if (choice == 0) {
                System.out.println("Logged out.");
                return;
            }
            System.out.println(customer);
        }
    }
}
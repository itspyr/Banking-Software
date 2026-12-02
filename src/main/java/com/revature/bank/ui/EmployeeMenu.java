package com.revature.bank.ui;

import com.revature.bank.model.Employee;

public class EmployeeMenu {

    private final NotesMenu notesMenu;
    private final ActivityLogMenu logMenu;
    private final InputReader in;

    public EmployeeMenu(NotesMenu notesMenu, ActivityLogMenu logMenu, InputReader in) {
        this.notesMenu = notesMenu;
        this.logMenu = logMenu;
        this.in = in;
    }

    public void show(Employee employee) {
        while (true) {
            System.out.println();
            System.out.println("=== Employee Menu (" + employee.getFirstName() + " " + employee.getLastName() + ") ===");
            System.out.println("1. Account notes");
            System.out.println("2. Activity logs");
            System.out.println("0. Log out");
            int choice = in.readInt("Choose: ", 0, 2);
            if (choice == 0) {
                System.out.println("Logged out.");
                return;
            }
            if (choice == 1) notesMenu.show(employee);
            if (choice == 2) logMenu.show(employee);
        }
    }
}
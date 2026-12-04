package com.revature.bank;

import com.revature.bank.config.AppConfig;
import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.ui.MainMenu;

public class Main {

    public static void main(String[] args) {
        MainMenu menu;
        try {
            menu = AppConfig.buildMainMenu();
        } catch (ExceptionInInitializerError e) {
            // ConnectionFactory couldn't read application.properties
            System.out.println("Could not start: " + e.getCause().getMessage());
            return;
        } catch (RuntimeException e) {
            System.out.println("Could not start: " + e.getMessage());
            ConnectionFactory.closeMongo();
            return;
        }

        try {
            menu.run();
        } finally {
            ConnectionFactory.closeMongo();
        }
    }
}

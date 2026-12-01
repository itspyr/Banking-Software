package com.revature.bank;

import com.revature.bank.config.AppConfig;
import com.revature.bank.config.ConnectionFactory;

// ...your imports stay here...

public class Main {

    public static void main(String[] args) {
        try {
            AppConfig.buildMainMenu().run();
        } finally {
            ConnectionFactory.closeMongo();
        }
    }
}
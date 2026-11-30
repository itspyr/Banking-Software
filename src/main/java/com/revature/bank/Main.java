package com.revature.bank;

import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.service.TagNormalizer;
import com.revature.bank.util.PasswordHasher;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        try (Connection conn = ConnectionFactory.getConnection()) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            System.out.println("Failed to connect. " + e.getMessage());
        }
        String h = PasswordHasher.hash("secret123");
        System.out.println(h);
        System.out.println(PasswordHasher.matches("secret123", h));
        System.out.println(PasswordHasher.matches("wrong", h));
    }
}
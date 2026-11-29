package com.revature.bank;

import com.revature.bank.config.ConnectionFactory;

import java.sql.Connection;
import java.sql.SQLException;


public class Main {
    public static void main(String[] args) {

        try (Connection conn = ConnectionFactory.getConnection()) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            System.out.println("Failed to connect. " + e.getMessage());
        }
    }
}
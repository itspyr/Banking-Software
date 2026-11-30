package com.revature.bank;

import com.mongodb.client.MongoDatabase;
import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.dao.mongo.MongoAccountNoteDao;
import com.revature.bank.dao.mongo.MongoActivityLogDao;
import com.revature.bank.model.AccountNote;
import com.revature.bank.model.ActivityLog;
import com.revature.bank.ui.InputReader;
import com.revature.bank.util.PasswordHasher;

import org.bson.Document;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        try (Connection conn = ConnectionFactory.getConnection()) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            System.out.println("Failed to connect. " + e.getMessage());
        }
        InputReader in = new InputReader(new Scanner(System.in));
        int choice = in.readInt("Pick 1-3: ", 1, 3);
        BigDecimal amt = in.readMoney("Amount: ");
        System.out.println("Got " + choice + " and $" + amt);
    }
}
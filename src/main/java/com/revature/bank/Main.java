package com.revature.bank;

import com.mongodb.client.MongoDatabase;
import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.dao.mongo.MongoAccountNoteDao;
import com.revature.bank.dao.mongo.MongoActivityLogDao;
import com.revature.bank.model.AccountNote;
import com.revature.bank.model.ActivityLog;
import com.revature.bank.model.Employee;
import com.revature.bank.service.NoteService;
import com.revature.bank.ui.InputReader;
import com.revature.bank.ui.NotesMenu;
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
        var db = ConnectionFactory.getMongoDatabase();
        NoteService notes = new NoteService(new MongoAccountNoteDao(db), new MongoActivityLogDao(db));
        Employee dana = new Employee(1, "Dana", "Reyes", "dana.reyes@bank.com", "");

        new NotesMenu(notes, in).show(dana);
        ConnectionFactory.closeMongo();
    }
}
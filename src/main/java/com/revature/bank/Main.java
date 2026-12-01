package com.revature.bank;

import com.mongodb.client.MongoDatabase;
import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.dao.EmployeeDao;
import com.revature.bank.dao.jdbc.JdbcEmployeeDao;
import com.revature.bank.dao.mongo.MongoAccountNoteDao;
import com.revature.bank.dao.mongo.MongoActivityLogDao;
import com.revature.bank.model.AccountNote;
import com.revature.bank.model.ActivityLog;
import com.revature.bank.model.Employee;
import com.revature.bank.service.ActivityLogService;
import com.revature.bank.service.NoteService;
import com.revature.bank.ui.ActivityLogMenu;
import com.revature.bank.ui.InputReader;
import com.revature.bank.ui.NotesMenu;
import com.revature.bank.util.PasswordHasher;

import org.bson.Document;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

// ...your imports stay here...

public class Main {

    public static void main(String[] args) {

        try (Connection conn = ConnectionFactory.getConnection()) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            System.out.println("Failed to connect. " + e.getMessage());
        }

        EmployeeDao dao = new JdbcEmployeeDao();
        System.out.println(dao.findByEmail("dana.reyes@bank.com"));
        System.out.println(dao.findByEmail("nobody@bank.com"));
    }
}
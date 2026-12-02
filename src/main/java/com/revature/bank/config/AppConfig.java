package com.revature.bank.config;

import com.mongodb.client.MongoDatabase;
import com.revature.bank.dao.mongo.MongoAccountNoteDao;
import com.revature.bank.dao.mongo.MongoActivityLogDao;
import com.revature.bank.dao.postgres.AccountDaoPostgres;
import com.revature.bank.dao.postgres.CustomerDaoPostgres;
import com.revature.bank.dao.postgres.EmployeeDaoPostgres;
import com.revature.bank.dao.postgres.TransactionDaoPostgres;
import com.revature.bank.service.AccountService;
import com.revature.bank.service.ActivityLogService;
import com.revature.bank.service.AuthService;
import com.revature.bank.service.EmployeeService;
import com.revature.bank.service.NoteService;
import com.revature.bank.exception.DataAccessException;
import com.revature.bank.ui.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class AppConfig {

    public static MainMenu buildMainMenu() {
        checkPostgres();
        InputReader in = new InputReader(new Scanner(System.in));
        MongoDatabase mongo = ConnectionFactory.getMongoDatabase();

        // DAOs: Postgres
        CustomerDaoPostgres customerDao = new CustomerDaoPostgres();
        EmployeeDaoPostgres employeeDao = new EmployeeDaoPostgres();
        AccountDaoPostgres accountDao = new AccountDaoPostgres();
        TransactionDaoPostgres transactionDao = new TransactionDaoPostgres();

        // DAOs: Mongo (constructors create indexes, so this is also the "is Mongo up?" check)
        MongoAccountNoteDao noteDao;
        MongoActivityLogDao logDao;
        try {
            noteDao = new MongoAccountNoteDao(mongo);
            logDao = new MongoActivityLogDao(mongo);
        } catch (RuntimeException e) {
            throw new DataAccessException("Can't reach MongoDB. Is it running, and is mongo.uri correct?", e);
        }

        // services
        NoteService noteService = new NoteService(noteDao, logDao, accountDao);
        ActivityLogService logService = new ActivityLogService(logDao);
        AuthService authService = new AuthService(customerDao, employeeDao);
        AccountService accountService = new AccountService(accountDao, transactionDao);
        EmployeeService employeeService = new EmployeeService(
                customerDao, accountDao, transactionDao, noteService, logService);

        // menus
        EmployeeMenu employeeMenu = new EmployeeMenu(employeeService, noteService,
                new NotesMenu(noteService, in), new ActivityLogMenu(logService, in), in);
        CustomerMenu customerMenu = new CustomerMenu(accountService, authService, in);
        return new MainMenu(authService, customerMenu, employeeMenu, in);
    }

    // fail fast with a clear message instead of a stack trace at the first login
    private static void checkPostgres() {
        try (Connection ignored = ConnectionFactory.getConnection()) {
            // connected fine
        } catch (SQLException e) {
            throw new DataAccessException("Can't reach PostgreSQL. Is it running, and are the db.* settings correct?", e);
        }
    }
}

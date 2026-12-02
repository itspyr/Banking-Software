package com.revature.bank.config;

import com.mongodb.client.MongoDatabase;
import com.revature.bank.dao.postgres.AccountDaoPostgres;
import com.revature.bank.dao.postgres.CustomerDaoPostgres;
import com.revature.bank.dao.postgres.EmployeeDaoPostgres;
import com.revature.bank.dao.postgres.TransactionDaoPostgres;
import com.revature.bank.dao.mongo.MongoAccountNoteDao;
import com.revature.bank.dao.mongo.MongoActivityLogDao;
import com.revature.bank.service.*;
import com.revature.bank.ui.*;

import java.util.Scanner;

public class AppConfig {

    public static MainMenu buildMainMenu() {
        InputReader in = new InputReader(new Scanner(System.in));
        MongoDatabase mongo = ConnectionFactory.getMongoDatabase();

        // DAOs
        MongoActivityLogDao logDao = new MongoActivityLogDao(mongo);
        MongoAccountNoteDao noteDao = new MongoAccountNoteDao(mongo);
        EmployeeDaoPostgres employeeDao = new EmployeeDaoPostgres();

        // services
        CustomerDaoPostgres customerDao = new CustomerDaoPostgres();
        AccountDaoPostgres accountDao = new AccountDaoPostgres();
        TransactionDaoPostgres transactionDao = new TransactionDaoPostgres();

        NoteService noteService = new NoteService(noteDao, logDao);
        ActivityLogService logService = new ActivityLogService(logDao);
        AuthService authService = new AuthService(customerDao, employeeDao);
        AccountService accountService = new AccountService(accountDao, transactionDao);
        EmployeeService employeeService = new EmployeeService(
                customerDao, accountDao, transactionDao, noteService, logService);

        // menus
        EmployeeMenu employeeMenu = new EmployeeMenu(employeeService, noteService,
                new NotesMenu(noteService, in), new ActivityLogMenu(logService, in), in);
        return new MainMenu(authService, new CustomerMenu(accountService, authService, in), employeeMenu, in);
    }
}
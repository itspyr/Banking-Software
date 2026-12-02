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
import com.revature.bank.ui.*;

import java.util.Scanner;

public class AppConfig {

    public static MainMenu buildMainMenu() {
        InputReader in = new InputReader(new Scanner(System.in));
        MongoDatabase mongo = ConnectionFactory.getMongoDatabase();

        // DAOs: Postgres
        CustomerDaoPostgres customerDao = new CustomerDaoPostgres();
        EmployeeDaoPostgres employeeDao = new EmployeeDaoPostgres();
        AccountDaoPostgres accountDao = new AccountDaoPostgres();
        TransactionDaoPostgres transactionDao = new TransactionDaoPostgres();

        // DAOs: Mongo
        MongoAccountNoteDao noteDao = new MongoAccountNoteDao(mongo);
        MongoActivityLogDao logDao = new MongoActivityLogDao(mongo);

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
}
package com.revature.bank;

import com.mongodb.client.MongoDatabase;
import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.dao.mongo.MongoAccountNoteDao;
import com.revature.bank.model.AccountNote;
import com.revature.bank.util.PasswordHasher;

import org.bson.Document;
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
        MongoDatabase mongo = ConnectionFactory.getMongoDatabase();
        mongo.runCommand(new Document("ping", 1));
        System.out.println("Mongo connected!");
        ConnectionFactory.closeMongo();
        AccountNoteDao dao = new MongoAccountNoteDao(ConnectionFactory.getMongoDatabase());
        dao.create(new AccountNote(1, 1, "Test note", List.of("general"), null));
        System.out.println(dao.findByAccountId(1));
        ConnectionFactory.closeMongo();
    }

}
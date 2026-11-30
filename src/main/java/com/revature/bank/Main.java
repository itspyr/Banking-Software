package com.revature.bank;

import com.mongodb.client.MongoDatabase;
import com.revature.bank.config.ConnectionFactory;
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
    }

}
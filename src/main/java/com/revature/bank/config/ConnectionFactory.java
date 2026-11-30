package com.revature.bank.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;


public class ConnectionFactory {

    private static final Properties props = new Properties();

    // static block = runs ONCE, the first time this class is used
    static {
        try (InputStream in = ConnectionFactory.class.getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (in == null) { // if IN is null then throw runtimeexception
                throw new RuntimeException("application.properties not found. Copy application.properties.EXAMPLE and fill in your values.");
            }
            props.load(in); // load the file into props


        } catch (Exception e) {
            throw new RuntimeException("Could not load application.properties", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        // pulls user, url, and pass from props
        return DriverManager.getConnection(props.getProperty("db.url"), props.getProperty("db.user"), props.getProperty("db.password"));
    }
    private static MongoClient mongoClient;

    public static MongoDatabase getMongoDatabase() {
        if (mongoClient == null) {
            mongoClient = MongoClients.create(props.getProperty("mongo.uri"));
        }
        return mongoClient.getDatabase(props.getProperty("mongo.database"));
    }

    public static void closeMongo() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
        }
    }
}